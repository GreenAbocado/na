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
		// 웹훅은 결제를 REFUNDED로 바꾸지 않음(A안, 12/2 김명현 님과 결정)
		// → 이 메서드가 결제를 REFUNDED로 바꾸는 유일한 경로
		payment.markAsRefunded();

		// 2. 환불 이력 저장 (payment_id unique라 중복 환불은 DB에서도 막힘)
		Refund refund = refundRepository.save(Refund.create(payment, reason));

		// 3. 주문 취소 + 재고 복구 (같은 트랜잭션이라 실패하면 1, 2번도 롤백)
		orderPaymentPort.cancelByRefund(payment.getOrderId());

		return refund;
	}
}