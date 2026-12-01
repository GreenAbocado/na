package com.na.project.domain.payment.port;

import org.springframework.stereotype.Component;

/**
 * TODO(재원): 주문 쪽 실제 구현체가 머지되면 이 클래스는 삭제.
 * (구현체가 두 개가 되면 빈 충돌 발생)
 */
@Component
public class TemporaryOrderPaymentAdapter implements OrderPaymentPort {

    private static final String MESSAGE = "주문 연동 미구현: OrderPaymentPort 실제 구현체 필요";

    @Override
    public OrderPaymentInfo getPaymentInfo(Long orderId) {
        throw new UnsupportedOperationException(MESSAGE);
    }

    @Override
    public void markPaid(Long orderId) {
        throw new UnsupportedOperationException(MESSAGE);
    }

    @Override
    public void cancelByPaymentFailure(Long orderId) {
        throw new UnsupportedOperationException(MESSAGE);
    }

    @Override
    public void cancelByRefund(Long orderId) {
        throw new UnsupportedOperationException(MESSAGE);
    }
}