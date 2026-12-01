package com.na.project.domain.payment.port;

/**
 * 결제가 주문 도메인에 요구하는 기능.
 * 실제 구현은 주문 담당(재원 님)이 한다.
 */
public interface OrderPaymentPort {

    // 주문 금액, 회원 ID, 상태 조회
    OrderPaymentInfo getPaymentInfo(Long orderId);

    // 결제 확정 시: 주문을 결제 완료로 변경
    void markPaid(Long orderId);

    // 결제 실패·보상 취소 시: 주문 취소 + 재고 복구
    void cancelByPaymentFailure(Long orderId);

    // 환불 시: 주문 취소 + 재고 복구 (성제 님 파트)
    void cancelByRefund(Long orderId);
}
