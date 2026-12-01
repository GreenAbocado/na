package com.na.project.domain.payment.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.na.project.domain.payment.entity.Payment;
import com.na.project.domain.payment.entity.Refund;
import com.na.project.domain.payment.port.OrderPaymentPort;
import com.na.project.domain.payment.repository.PaymentRepository;
import com.na.project.domain.payment.repository.RefundRepository;
import com.na.project.global.exception.CustomException;
import com.na.project.global.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RefundCommandService {

	private final PaymentRepository paymentRepository;
	private final RefundRepository refundRepository;
	private final OrderPaymentPort orderPaymentPort;

	// PG 취소가 성공한 뒤에만 호출. DB 변경만 담당
	@Transactional
	public Refund completeRefund(Long paymentId, String reason) {
		Payment payment = paymentRepository.findById(paymentId)
			.orElseThrow(() -> new CustomException(ErrorCode.PAYMENT_NOT_FOUND));

		// 1. 결제 상태 PAID → REFUNDED (아니면 INVALID_PAYMENT_STATUS)
		// TODO(명현 님 확인 필요): 웹훅이 먼저 REFUNDED로 변경한 경우 여기서 INVALID_PAYMENT_STATUS가 발생합니다.
		//  (PG 환불은 정상 처리되었는데 응답만 오류가 되는 상황)
		payment.markAsRefunded();

		// 2. 환불 이력 저장 (payment_id unique라 중복 환불은 DB에서도 막힘)
		Refund refund = refundRepository.save(Refund.create(payment, reason));

		// 3. 주문 취소 + 재고 복구 (같은 트랜잭션이라 실패하면 1, 2번도 롤백)
		orderPaymentPort.cancelByRefund(payment.getOrderId());

		return refund;
	}
}