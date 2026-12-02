package com.na.project.domain.payment.dto;

import java.time.LocalDateTime;

import com.na.project.domain.payment.entity.Payment;

public record PaymentResponse(
        String portonePaymentId,
        Long orderId,
        int totalAmount,
        String status,         // IN_PROGRESS / PAID / FAILED / REFUNDED
        LocalDateTime paidAt   // 결제 완료 전이면 null
) {
    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(
                payment.getPortonePaymentId(),
                payment.getOrderId(),
                payment.getTotalAmount(),
                payment.getStatus().name(),
                payment.getPaidAt()
        );
    }
}
