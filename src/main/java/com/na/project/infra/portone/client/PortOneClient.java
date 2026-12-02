package com.na.project.infra.portone.client;

import com.na.project.domain.payment.port.PaymentGateway;
import com.na.project.domain.payment.port.PaymentGatewayResponse;
import com.na.project.global.exception.CustomException;
import com.na.project.global.exception.ErrorCode;
import com.na.project.infra.portone.config.PortOneProperties;
import com.na.project.infra.portone.dto.PortOneCancelRequest;
import com.na.project.infra.portone.dto.PortOnePaymentResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
@Slf4j
public class PortOneClient implements PaymentGateway {

    private final RestClient portOneRestClient;
    private final PortOneProperties portOneProperties;

    @Override
    public PaymentGatewayResponse getPayment(String paymentId) {
        log.info("PortOne 결제 조회: {}", paymentId);

        // GET https://api.portone.io/payments/{paymentId}?storeId={storeId}
        PortOnePaymentResponse response = portOneRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/payments/{paymentId}")
                        .queryParam("storeId", portOneProperties.getStoreId())
                        .build(paymentId))
                .retrieve()
                .body(PortOnePaymentResponse.class);

        if (response == null || response.amount() == null) {
            throw new CustomException(ErrorCode.PG_COMMUNICATION_ERROR);
        }

        // PortOne 응답 → domain DTO로 변환
        return new PaymentGatewayResponse(
                response.id(),
                response.status(),
                response.amount().total()
        );
    }

    // 강의 5-3: Idempotency-Key + 네트워크 타임아웃 시 재시도 (최대 3회)
    @Override
    public void cancelPayment(String paymentId, String reason, String idempotencyKey) {
        log.info("PortOne 결제 취소 요청: paymentId={}, reason={}, idempotencyKey={}",
                paymentId, reason, idempotencyKey);

        int maxRetries = 3;
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                // POST https://api.portone.io/payments/{paymentId}/cancel
                portOneRestClient.post()
                        .uri("/payments/{paymentId}/cancel", paymentId)
                        .header("Idempotency-Key", "\"" + idempotencyKey + "\"") // 모든 재시도가 같은 키 사용
                        .body(new PortOneCancelRequest(reason, portOneProperties.getStoreId()))
                        .retrieve()
                        .toBodilessEntity();
                return; // 성공하면 종료
            } catch (ResourceAccessException e) {
                // 네트워크 타임아웃일 때만 재시도 (4xx는 재시도해도 의미 없음)
                log.warn("PortOne 취소 요청 타임아웃 (시도 {}/{})", attempt, maxRetries);
                if (attempt == maxRetries) throw e;
            }
        }
    }
}