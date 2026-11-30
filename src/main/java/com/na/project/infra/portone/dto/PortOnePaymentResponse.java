package com.na.project.infra.portone.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * PortOne V2 결제 조회 응답 (GET /payments/{paymentId})
 * 필요한 필드만 선언, 나머지는 @JsonIgnoreProperties로 무시
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PortOnePaymentResponse(
        String id,             // 결제 건 ID (우리가 생성한 paymentId)
        String status,         // READY, PAID, FAILED, CANCELLED, PARTIAL_CANCELLED
        PaymentAmount amount   // 결제 금액 세부 정보
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PaymentAmount(
            int total          // 총 결제 금액
    ) {}
}
