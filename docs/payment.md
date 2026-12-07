# 결제

> 담당: 김다현
> PortOne V2(KG이니시스 테스트 채널)를 이용한 결제 확정·조회와 주문 연동

[← README로 돌아가기](../README.md)

---

## 기능

| 기능 | 설명 |
|---|---|
| 결제 생성 | 주문 생성 시 결제(IN_PROGRESS)를 함께 만들고, 서버가 결제 ID(`pay_` + UUID)를 발급 |
| 결제 확정 | 결제창 결제 후 서버가 PortOne에 **재조회**해 상태와 금액을 검증하고 확정 |
| 웹훅 확정 | 사용자가 확정 요청을 못 보내도 PortOne 웹훅(Paid/Failed)으로 같은 확정 로직 실행 |
| 결제 조회 | 본인 결제 상태 조회 (타임아웃 후 최종 상태 확인용) |
| 보상 취소 | PG 결제 후 서버 처리가 실패하면 PG 취소로 되돌림 |

---

## API

| Method | URL | 설명 | 인증 |
|---|---|---|---|
| POST | `/payments/confirm` | 결제 확정 | 회원 |
| GET | `/payments/{portonePaymentId}` | 결제 조회 | 회원 (본인) |
| POST | `/payments/webhook` | PortOne 웹훅 수신 | 서명 검증 |

요청·응답 상세는 [OpenAPI 명세](api/openapi.json)를 참고하세요.

### 주요 에러 코드

| 코드                     | HTTP | 상황                                                     |
|--------------------------|------|----------------------------------------------------------|
| `PAYMENT_NOT_FOUND`      | 404  | 결제가 없음 (우리 DB에 없거나, PortOne에 결제 내역 없음 = 결제창 결제 전, 상태 유지) |
| `AMOUNT_MISMATCH`        | 400  | PortOne 결제 금액과 주문 금액이 다름 (PG 취소 후 FAILED) |
| `PAYMENT_NOT_PAID`       | 400  | PortOne 결제 상태가 PAID가 아님                          |
| `INVALID_PAYMENT_STATUS` | 409  | 이미 처리된 결제 (IN_PROGRESS가 아님)                    |
| `PG_COMMUNICATION_ERROR` | 502  | PortOne 응답을 받지 못함 (상태 유지, 조회 API로 재확인)  |                                                      |

---

## 결제 흐름

```
[클라이언트]                [서버]                         [PortOne]
    │  1. 주문 생성 ───────▶ 주문 + 결제(IN_PROGRESS) 생성
    │  ◀──── portonePaymentId, 금액
    │  2. 결제창 ─────────────────────────────────────────▶ 결제
    │  3. 결제 확정 요청 ──▶ PortOne 재조회 ───────────────▶
    │                       금액 검증 → PAID, 주문 확정
    │                       ◀────────────── 4. 웹훅(Paid/Failed)
    │                       같은 확정 로직 (먼저 온 요청만 처리)
```

### 결제 상태

```
IN_PROGRESS ──확정 성공──▶ PAID ──환불──▶ REFUNDED
     │
     └──결제 실패·금액 불일치──▶ FAILED
```

---

## 패키지 구조

```
payment
├── controller   PaymentController, RefundController(환불)
├── dto          PaymentConfirmRequest/Response, PaymentResponse,
│                PaymentCancelRequest/Response(환불)
├── entity       Payment, PaymentStatus, Refund(환불)
├── port         PaymentGateway, PaymentGatewayResponse → PG(PortOne) 통신 인터페이스
│                OrderPaymentPort, OrderPaymentInfo     → 주문 도메인 통신 인터페이스
├── repository   PaymentRepository, RefundRepository(환불)
└── service      PaymentFacade          (흐름 지휘, 트랜잭션 밖에서 PG 호출)
                 PaymentCommandService  (DB 변경, @Transactional)
                 PaymentService         (생성·조회)
                 RefundFacade, RefundCommandService(환불, 같은 Facade 구조)
```

결제는 주문 엔티티를 직접 참조하지 않고 `orderId`와 `OrderPaymentPort`로만 주문과 통신합니다. 구현체(`OrderPaymentAdapter`)는 주문 패키지에 있습니다.

---

## 설계 포인트

| 고민 | 선택 | 이유 |
|---|---|---|
| Confirm과 웹훅이 동시에 오면? | 조건부 UPDATE (`WHERE status = 'IN_PROGRESS'`) | 락 없이 DB가 원자적으로 처리, 먼저 온 요청만 성공 |
| 클라이언트 금액을 믿어도 되나? | PortOne에 결제 ID로 재조회해 금액 비교 | 금액 조작·웹훅 위조 방지 |
| PG 호출과 DB 변경을 한 트랜잭션에? | Facade(트랜잭션 밖) + CommandService(트랜잭션 안) | PG 결제는 롤백 불가, 커넥션 점유 최소화 |
| PG 조회 타임아웃은 실패인가? | "모름" → IN_PROGRESS 유지 + 502 | 실제로는 결제가 끝났을 수 있음 |
| 이중 결제는 어떻게 막나? | 서버가 주문마다 결제 ID 하나만 발급, PortOne이 같은 ID 재결제 거절 | 별도 멱등성 키 불필요 |
| 주문 파트가 늦어지면? | `OrderPaymentPort` 인터페이스로 분리 | 주문 없이 결제 개발·테스트 가능 |
| 웹훅 이벤트는 다 처리? | Paid·Failed만 확정 로직, 나머지는 기록만 | Ready로 확정하면 결제 중인 건이 실패 처리됨 |

---

## 테스트

| 종류 | 내용 |
|---|---|
| 단위 테스트 | `PaymentFacadeTest`, `PaymentServiceTest` — 성공, 금액 불일치, 미결제, 타임아웃 등 |
| 동시성 테스트 | `PaymentConfirmConcurrencyTest` — 확정 요청 10건 동시 실행 → 1건 성공, 9건 409 |
| 통합 테스트 | Postman + 테스트 결제로 주문 → 결제 → 확정(웹훅) → 조회 → 환불 전체 확인 |

통합 테스트에서 확인한 것
- 금액이 다르면 결제 직후 자동 취소(보상 취소)되어 환불까지 완료
- 웹훅이 Confirm보다 먼저 도착해도 결제는 한 번만 확정

---

## 로컬에서 결제 테스트하기

1. 서버 실행 (PortOne 환경변수 설정 필요 → [실행 방법](../README.md#실행-방법))
2. Postman으로 로그인 → 장바구니 담기 → 주문 생성
3. 주문 응답의 **`portonePaymentId`와 금액**을 확인
4. `http://localhost:8080/payment-test/index.html`에서 결제 ID와 금액을 **그대로** 입력하고 결제 (로컬 전용, 운영에서는 차단)
5. Postman으로 `POST /payments/confirm` 호출
   - 웹훅이 먼저 도착했다면 409(이미 처리된 결제)가 정상
6. `GET /payments/{portonePaymentId}`로 PAID 확인

> 결제 ID와 금액이 주문 응답과 다르면 결제 직후 자동 취소됩니다. 한 번 결제·취소된 결제 ID는 재사용할 수 없으니 주문부터 다시 만들어 주세요.

---

## 트러블슈팅

| 주제 | 요약 |
|---|---|
| 결제 확정과 웹훅 동시 도착 | 조건부 UPDATE로 한 번만 확정. 동시성 테스트 + 실제 결제로 검증 |
| 금액 불일치 시 자동 환불 | PortOne 재조회로 금액 검증, 다르면 보상 취소 |
| PortOne 응답이 없으면? | 타임아웃은 "모름"으로 상태 유지. 404가 통신 실패로 보이던 문제를 AOP 로그로 발견 |

상세: [트러블슈팅 모음](troubleshooting.md#결제-김다현)

---

## 알려진 한계

- 오래 IN_PROGRESS로 남은 결제를 PortOne과 대조하는 정리 작업은 없음
- 보상 취소 자체가 실패하면 로그를 남기고 수동 처리
- 부분 환불, 포인트 복합결제, 정기 구독결제는 미구현 (현재 구조에서 확장 가능)