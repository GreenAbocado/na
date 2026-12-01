package com.na.project.domain.payment.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import com.na.project.domain.payment.dto.PaymentCancelRequest;
import com.na.project.domain.payment.dto.PaymentCancelResponse;
import com.na.project.domain.payment.entity.Payment;
import com.na.project.domain.payment.entity.PaymentStatus;
import com.na.project.domain.payment.entity.Refund;
import com.na.project.domain.payment.port.OrderPaymentInfo;
import com.na.project.domain.payment.port.OrderPaymentPort;
import com.na.project.domain.payment.port.PaymentGateway;
import com.na.project.global.exception.CustomException;
import com.na.project.global.exception.ErrorCode;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class RefundFacade {

	// PortOne 취소 API 409 응답의 type (PaymentAlreadyCancelledError)
	// TODO(성제): 실제 응답 로그로 값 확인 예정
	private static final String PG_ALREADY_CANCELLED = "PAYMENT_ALREADY_CANCELLED";

	private final PaymentService paymentService;
	private final RefundCommandService refundCommandService;
	private final PaymentGateway paymentGateway;
	private final OrderPaymentPort orderPaymentPort;

	// 트랜잭션을 걸지 않는다: PG 호출을 DB 트랜잭션 밖에서 먼저 한다
	public PaymentCancelResponse cancel(Long memberId, String portonePaymentId, PaymentCancelRequest request) {
		// 1. 결제 조회 (없으면 404)
		Payment payment = paymentService.findByPortonePaymentId(portonePaymentId);

		// 2. 본인 결제인지 확인 (아니면 403)
		OrderPaymentInfo order = orderPaymentPort.getPaymentInfo(payment.getOrderId());
		if (!order.memberId().equals(memberId)) {
			throw new CustomException(ErrorCode.FORBIDDEN_PAYMENT);
		}

		// 3. PAID 상태만 환불 가능 (아니면 409)
		if (payment.getStatus() != PaymentStatus.PAID) {
			throw new CustomException(ErrorCode.INVALID_PAYMENT_STATUS);
		}

		// 4. PG 취소 먼저. 같은 요청 안에서 재시도해도 같은 키를 쓰도록 한 번만 생성
		//    (PortOne은 서로 다른 요청에 같은 멱등 키를 쓰지 말라고 하므로 요청마다 새로 만든다)
		String idempotencyKey = UUID.randomUUID().toString();
		try {
			paymentGateway.cancelPayment(portonePaymentId, request.cancelReason(), idempotencyKey);
		} catch (HttpClientErrorException e) {
			// PortOneClient는 4xx를 HttpClientErrorException 그대로 던진다
			if (isAlreadyCancelled(e)) {
				// PG에서는 이미 환불됨 → 예외 없이 아래 5번으로 진행해 DB만 따라잡는다
				log.warn("PG에서 이미 취소된 결제, DB만 반영: portonePaymentId={}", portonePaymentId);
			} else {
				log.error("PG 취소 거절: portonePaymentId={}, status={}, body={}",
					portonePaymentId, e.getStatusCode(), e.getResponseBodyAsString(), e);
				throw new CustomException(ErrorCode.PG_COMMUNICATION_ERROR);
			}
		} catch (RestClientException e) {
			// 타임아웃(3회 재시도 후), 5xx 등 → 취소됐는지 알 수 없으므로 결제는 PAID 그대로 두고 재시도할 수 있게 한다
			log.error("PG 취소 통신 오류: portonePaymentId={}", portonePaymentId, e);
			throw new CustomException(ErrorCode.PG_COMMUNICATION_ERROR);
		}

		// 5. PG 취소 성공 → DB 반영 (결제 상태, 환불 이력, 주문 취소·재고 복구)
		// TODO(명현 님 확인 필요): PG 취소 후 PortOne이 취소 웹훅을 보낼 수 있습니다.
		//  웹훅이 결제 상태를 바꾸지 않고 IGNORED로만 기록한다면(A안) 이 흐름이 REFUNDED로 바꾸는 유일한 경로입니다.
		//  웹훅에서도 REFUNDED로 바꾸신다면(B안) completeRefund에서 이미 환불된 결제를 처리하도록 수정이 필요합니다.
		Refund refund;
		try {
			refund = refundCommandService.completeRefund(payment.getId(), request.cancelReason());
		} catch (RuntimeException e) {
			// 돈은 이미 돌려줬는데 DB 반영 실패 → 사용자가 재요청하면 위 4번의 "이미 취소됨" 경로로 DB를 맞춘다
			log.error("PG 취소는 성공했으나 DB 반영 실패, 재처리 필요: portonePaymentId={}", portonePaymentId, e);
			throw e;
		}

		return PaymentCancelResponse.of(payment, refund);
	}

	// PortOne 취소 API의 409 PaymentAlreadyCancelledError 판별
	private boolean isAlreadyCancelled(HttpClientErrorException e) {
		return e.getStatusCode().value() == 409
			&& e.getResponseBodyAsString().contains(PG_ALREADY_CANCELLED);
	}
}