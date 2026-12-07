# Webhook.md

포트원 (PortOne) 결제 웹훅을 수신·검증하고, 이벤트 이력 기록 및 결제 확정 흐름과 연결하는 컴포넌트 문서입니다.

---

## 📌 담당 기능 요약

* **웹훅 서명 및 헤더 검증 (`PortOneWebhookVerifier`, `WebhookController`)**: `POST /payments/webhook` 요청의 `webhook-id`,
  `webhook-timestamp`, `webhook-signature` 헤더와 원문 `body`를 포트원 SDK (`WebhookVerifier`)로 검증하며, 검증 실패 시 `401 Unauthorized`를
  반환합니다.
* **웹훅 이벤트 수신 이력 관리 (`WebhookEvent`, `WebhookEventService`)**: `webhook_events` 테이블에 `webhookId` 기준 중복 여부를 확인해
  `RECEIVED` 상태로 저장하고, 처리 결과에 따라 `PROCESSED`, `IGNORED`, `FAILED` 및 `finishedAt`·`failureReason`을 기록합니다.
* **이벤트 라우팅 및 결제 확정 연동 (`WebhookHandler`)**: `WebhookTransactionPaid`, `WebhookTransactionFailed` 이벤트를
  `PaymentFacade.confirmPayment`로 연결하며, 취소 웹훅 (`WebhookTransactionCancelledCancelled`)이나 미지원 이벤트는 별도 상태 변경 없이 `IGNORED`로
  기록합니다.

---

## 💡 주요 API

| Method | Endpoint            | 요청 헤더 / 바디                                                        | 응답                          | 설명                                       |
|:-------|:--------------------|:------------------------------------------------------------------------|:------------------------------|:-------------------------------------------|
| `POST` | `/payments/webhook` | `webhook-id`, `webhook-timestamp`, `webhook-signature`, raw JSON `body` | `200 OK` / `401 Unauthorized` | 포트원 웹훅 수신, 서명 검증 및 이벤트 처리 |

---

## 🔨 설계 포인트 / 고민한 점

* **컨트롤러에서 원문 `String body` 수신 및 검증 선행**: `WebhookController`가 파싱된 DTO가 아닌 원문 `body` 문자열과 서명 헤더를 그대로
  `PortOneWebhookVerifier.verify`에 넘겨 서명 위변조 검증을 먼저 수행하고, 실패 시 비즈니스 핸들러 호출 없이 `401`로 조기 차단합니다.
* **단건 확정 (`PaymentFacade.confirmPayment`) 로직 재사용 및 웹훅 이력 추적 분리**: 결제 완료 (`WebhookTransactionPaid`)와 결제 실패
  (`WebhookTransactionFailed`) 웹훅 모두 `PaymentFacade.confirmPayment`로 위임해 결제 검증/확정 기준을 일원화하고, 웹훅 자체의 수신·처리 상태는
  `WebhookEvent`로 별도 남깁니다.
* **취소 웹훅 의도적 `IGNORED` 처리**: `WebhookTransactionCancelledCancelled`는 상태 변경을 수행하지 않고 `"취소 웹훅은 기록만 (환불 API가 상태 변경)"` 사유로
  `IGNORED` 처리해 환불/취소 상태 변경 주체와 충돌하지 않도록 구분했습니다.
* **예외 유형별 `PROCESSED` / `IGNORED` / `FAILED` 구분**: `INVALID_PAYMENT_STATUS`는 이미 처리된 건으로 보아 `IGNORED`,
  `PAYMENT_NOT_PAID`·`AMOUNT_MISMATCH`는 확정 로직에서 실패/취소 처리가 끝난 건으로 보아 `PROCESSED`, 그 외 `CustomException` 및 예기치 못한 예외는
  `FAILED`로 기록합니다.

---
