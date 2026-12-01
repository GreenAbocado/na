package com.na.project.domain.payment.port;

public record OrderPaymentInfo(
        Long orderId,
        Long memberId,
        int totalAmount,
        String status
) {}