package com.na.project.infra.portone.dto;

/**
 * PortOne V2 결제 취소 요청 (POST /payments/{paymentId}/cancel)
 * 현재는 전액 완불만 고려함
 */
public record PortOneCancelRequest(
        String reason,   // [필수] 취소 사유
        String storeId   // [조건부] 하위 상점 사용 시 필수
) {}