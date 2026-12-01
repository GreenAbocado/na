package com.na.project.domain.payment.dto;

import java.time.LocalDateTime;

import com.na.project.domain.payment.entity.Payment;
import com.na.project.domain.payment.entity.PaymentStatus;
import com.na.project.domain.payment.entity.Refund;

public record PaymentCancelResponse(
	String portonePaymentId,
	Long orderId,
	int totalAmount,      // 환불 금액 = 결제 금액 (전액 환불)
	String status,        // REFUNDED
	LocalDateTime refundedAt
) {
	public static PaymentCancelResponse of(Payment payment, Refund refund) {
		return new PaymentCancelResponse(
			payment.getPortonePaymentId(),
			payment.getOrderId(),
			payment.getTotalAmount(),
			PaymentStatus.REFUNDED.name(),
			refund.getRefundedAt()
		);
	}
}