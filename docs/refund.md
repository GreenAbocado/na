> 담당: 문성제
> 결제가 끝난 (`PAID`) 건을 사용자가 전액 환불하는 기능입니다.
> PortOne에 결제 취소를 요청하고, 성공하면 결제 상태, 환불 이력, 주문 취소와 재고 복구를 한 번에 반영합니다.

## API 한눈에 보기

| 기능            | Method | URL                                   | 인증 | 응답                        |
|-----------------|--------|---------------------------------------|------|-----------------------------|
| 결제 취소(환불) | POST   | `/payments/{portonePaymentId}/cancel` | 회원 | 200 `PaymentCancelResponse` |

- `portonePaymentId`는 서버가 발급한 `pay_` + UUID 형태의 결제 ID입니다.
- 전액 환불만 지원합니다. 결제 1건당 환불은 1건입니다.
- 로그인한 회원의 ID는 `@AuthenticationPrincipal Long memberId`로 받고, 본인의 결제만 환불할 수 있습니다.

### 요청 `PaymentCancelRequest`

```json
{
  "cancelReason": "단순 변심"
}
```

| 필드         | 규칙             |
|--------------|------------------|
| cancelReason | 필수, 500자 이내 |

### 응답 `PaymentCancelResponse`

```json
{
  "portonePaymentId": "pay_xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx",
  "orderId": 10,
  "totalAmount": 5000,
  "status": "REFUNDED",
  "refundedAt": "2026-12-01T10:00:00"
}
```

## 처리 흐름

```
클라이언트 -> RefundController -> RefundFacade (트랜잭션 없음)
                                   1. 결제 조회
                                   2. 본인 결제 확인
                                   3. PAID 상태 확인
                                   4. PG 취소 요청 (PortOne)        <- DB 트랜잭션 밖에서 먼저
                                   5. RefundCommandService (트랜잭션)  <- PG 취소가 성공한 뒤에만
                                        - 결제 상태 PAID -> REFUNDED
                                        - 환불 이력(Refund) 저장
                                        - 주문 취소 + 재고 복구
```

| 단계         | 하는 일                                                                 | 실패하면                     |
|--------------|-------------------------------------------------------------------------|------------------------------|
| 1. 결제 조회 | `portonePaymentId`로 결제를 찾습니다.                                   | 404 `PAYMENT_NOT_FOUND`      |
| 2. 본인 확인 | 결제의 주문을 조회해 주문한 회원과 로그인한 회원을 비교합니다.          | 403 `FORBIDDEN_PAYMENT`      |
| 3. 상태 확인 | `PAID`인 결제만 환불할 수 있습니다.                                     | 409 `INVALID_PAYMENT_STATUS` |
| 4. PG 취소   | PortOne에 취소를 요청합니다. 요청마다 새 멱등 키(UUID)를 만듭니다.      | 아래 "PG 오류 처리" 참고     |
| 5. DB 반영   | 결제 상태, 환불 이력, 주문 취소·재고 복구를 한 트랜잭션으로 처리합니다. | 전체 롤백 후 예외 전달       |

### PG 오류 처리

| PortOne 응답                      | 처리                                   | DB 변경                         |
|-----------------------------------|----------------------------------------|---------------------------------|
| 타임아웃 (3회 재시도 후에도 실패) | 502 `PG_COMMUNICATION_ERROR`           | 없음 (`PAID` 유지, 재시도 가능) |
| 5xx                               | 502 `PG_COMMUNICATION_ERROR`           | 없음                            |
| 4xx (이미 취소된 결제, 409)       | 예외 없이 5단계로 진행해 DB만 따라잡음 | 있음                            |
| 그 밖의 4xx                       | 502 `PG_COMMUNICATION_ERROR`           | 없음                            |

## 데이터 모델

`refunds` 테이블 (`Refund` 엔티티, `BaseEntity` 상속)

| 컬럼        | 타입         | 제약                                                      |
|-------------|--------------|-----------------------------------------------------------|
| id          | BIGINT       | PK, AUTO_INCREMENT                                        |
| payment_id  | BIGINT       | FK(`payments.id`), UNIQUE, NOT NULL (결제 1건당 환불 1건) |
| reason      | VARCHAR(500) | NOT NULL, 환불 사유                                       |
| refunded_at | DATETIME     | NOT NULL, PG 취소 성공 후 저장하므로 항상 값이 있음       |
| created_at  | DATETIME     | NOT NULL, JPA Auditing                                    |
| updated_at  | DATETIME     | NOT NULL, JPA Auditing                                    |

결제 상태 전이

| 현재                 | 전이 가능        |
|----------------------|------------------|
| `IN_PROGRESS`        | `PAID`, `FAILED` |
| `PAID`               | `REFUNDED`       |
| `FAILED`, `REFUNDED` | 없음             |

## 클래스 구성

```
domain/payment
|-- controller
|   `-- RefundController.java
|-- dto
|   |-- PaymentCancelRequest.java
|   `-- PaymentCancelResponse.java
|-- entity
|   `-- Refund.java
|-- repository
|   `-- RefundRepository.java
`-- service
    |-- RefundFacade.java            # 흐름 지휘 (트랜잭션 없음, PG 취소 담당)
    `-- RefundCommandService.java    # DB 반영 (트랜잭션)
```

사용하는 다른 코드

| 코드                                                   | 용도                                                           |
|--------------------------------------------------------|----------------------------------------------------------------|
| `PaymentService.findByPortonePaymentId`                | 결제 조회                                                      |
| `Payment.markAsRefunded()`                             | `PAID`에서 `REFUNDED`로 전이 (아니면 `INVALID_PAYMENT_STATUS`) |
| `PaymentGateway.cancelPayment` (구현: `PortOneClient`) | PortOne 결제 취소                                              |
| `OrderPaymentPort.getPaymentInfo` / `cancelByRefund`   | 주문한 회원 확인 / 주문 취소와 재고 복구                       |

## 설계 포인트 / 고민한 점

| 주제                         | 고민한 점                                                                                              | 선택과 이유                                                                                                                                                                                               |
|------------------------------|--------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| PG 취소와 DB 반영의 순서     | DB를 먼저 바꾸면 PG 취소가 실패했을 때 DB만 `REFUNDED`가 됩니다.                                       | PG 취소를 먼저 하고, 성공한 뒤에만 DB에 반영합니다. PG 취소가 실패하면 DB는 그대로입니다.                                                                                                                 |
| 외부 호출과 트랜잭션         | 트랜잭션 안에서 PG를 호출하면 응답을 기다리는 동안 DB 커넥션을 잡고, 외부 호출은 롤백할 수도 없습니다. | `RefundFacade`(트랜잭션 없음)가 PG를 먼저 호출하고, `RefundCommandService`(트랜잭션)가 DB 변경만 담당하도록 나눴습니다.                                                                                   |
| PG 취소 성공 후 DB 반영 실패 | 돈은 돌려줬는데 서버는 `PAID`로 남는 불일치가 생깁니다.                                                | 사용자가 같은 요청을 다시 보내면 PortOne이 "이미 취소됨"(409)으로 응답하고, 이때 예외를 던지지 않고 DB 반영으로 진행해서 상태를 따라잡게 했습니다. 별도 상태값을 추가하지 않아도 재요청만으로 수렴합니다. |
| 오류 구분                    | 모든 PG 오류를 같은 방식으로 처리하면 "취소가 안 된 것"과 "취소됐는지 모르는 것"이 섞입니다.           | 4xx는 거절(DB 변경 없음), 타임아웃과 5xx는 "취소 여부를 모름"이라 `PAID`를 유지하고 재시도할 수 있게 했습니다. `RestClientException`의 하위 예외라서 `HttpClientErrorException`을 먼저 잡습니다.          |
| 멱등 키                      | 결제마다 고정된 키를 쓸지, 요청마다 새로 만들지                                                        | 요청마다 새 UUID를 만들고, 한 요청 안의 재시도에는 같은 키를 씁니다. PortOne이 서로 다른 요청에 같은 키를 쓰지 말라고 하는데, 재요청 때 `cancelReason`이 달라질 수 있어서 고정 키는 위험합니다.           |
| 환불 범위                    | 부분 환불을 지원할지                                                                                   | 전액 환불만 지원합니다. `refunds.payment_id`를 UNIQUE로 두어 결제 1건당 환불 1건을 DB에서도 보장합니다. 부분 환불을 도입하면 이 제약을 풀어야 합니다.                                                     |
| 본인 확인                    | 결제는 회원 ID를 직접 갖고 있지 않습니다.                                                              | `OrderPaymentPort`로 주문한 회원을 조회해서 비교합니다. 결제 도메인이 주문 도메인의 구현에 직접 의존하지 않습니다.                                                                                        |
| 주문 취소와 재고 복구        | 결제 상태만 바꾸고 주문과 재고를 놓치면 데이터가 어긋납니다.                                           | 결제 상태 변경, 환불 이력 저장, 주문 취소·재고 복구를 같은 DB 트랜잭션에 묶어서 하나라도 실패하면 전부 롤백됩니다.                                                                                        |

## 테스트

`RefundFacadeTest`, `RefundCommandServiceTest` (Mockito 단위 테스트, PG와 주문은 가짜로 대체)

```bash
./gradlew test --tests "*RefundFacadeTest" --tests "*RefundCommandServiceTest"
```

| 영역                    | 확인하는 것                                                |
|-------------------------|------------------------------------------------------------|
| 정상 환불               | PG 취소 후 DB 반영, `REFUNDED` 응답                        |
| 다른 회원의 결제        | `FORBIDDEN_PAYMENT`, PG를 호출하지 않음                    |
| 이미 환불된 결제        | `INVALID_PAYMENT_STATUS`, PG를 호출하지 않음               |
| PG 타임아웃, 5xx, 4xx   | `PG_COMMUNICATION_ERROR`, DB를 바꾸지 않음                 |
| PG에서 이미 취소됨(409) | 예외 없이 DB 반영까지 진행                                 |
| PG 처리 중 409          | `PG_COMMUNICATION_ERROR`, DB를 바꾸지 않음                 |
| PG 성공 후 DB 실패      | 예외를 그대로 전달                                         |
| DB 반영                 | `PAID`에서 `REFUNDED` 전이, 환불 이력 저장, 주문 취소 요청 |

실제 PortOne 연동과 결제부터 환불까지의 전체 흐름은 주문 구현이 머지된 뒤 Postman으로 확인할 예정입니다.
