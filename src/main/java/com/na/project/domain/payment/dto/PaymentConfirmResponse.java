package com.na.project.domain.payment.dto;

import java.time.LocalDateTime;

public record PaymentConfirmResponse(
        String portonePaymentId,
        Long orderId,
        int totalAmount,
        String status,
        LocalDateTime paidAt
) {}
