package com.na.project.domain.payment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PaymentCancelRequest(
	@NotBlank(message = "환불 사유는 필수입니다")
	@Size(max = 500, message = "환불 사유는 500자 이내여야 합니다")
	String cancelReason
) {
}