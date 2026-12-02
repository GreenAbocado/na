package com.na.project.domain.payment.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import com.na.project.domain.payment.dto.PaymentResponse;
import com.na.project.domain.payment.port.OrderPaymentInfo;
import com.na.project.domain.payment.port.OrderPaymentPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.na.project.domain.payment.entity.Payment;
import com.na.project.domain.payment.repository.PaymentRepository;
import com.na.project.global.exception.CustomException;
import com.na.project.global.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderPaymentPort orderPaymentPort;

    // 체크아웃(재원 님 OrderService)에서 호출 → 응답에 portonePaymentId, totalAmount 포함
    @Transactional
    public Payment createPayment(Long orderId, int totalAmount) {
        return paymentRepository.save(Payment.create(orderId, totalAmount));
    }

    // 웹훅(명현 님)에서도 사용
    public Payment findByPortonePaymentId(String portonePaymentId) {
        return paymentRepository.findByPortonePaymentId(portonePaymentId)
                .orElseThrow(() -> new CustomException(ErrorCode.PAYMENT_NOT_FOUND));
    }

    // 본인 결제 조회 (클라이언트 → 우리 서버)
    public PaymentResponse getMyPayment(Long memberId, String portonePaymentId) {
        Payment payment = findByPortonePaymentId(portonePaymentId);

        OrderPaymentInfo order = orderPaymentPort.getPaymentInfo(payment.getOrderId());
        if (!order.memberId().equals(memberId)) {
            throw new CustomException(ErrorCode.FORBIDDEN_PAYMENT);
        }

        return PaymentResponse.from(payment);
    }

    // 여러 주문 ID -> {orderId: paymentId} 맵 조회
    @Transactional(readOnly = true)
    public Map<Long, String> findPaymentIdMapByOrderIds(List<Long> orderIds) {
        if (orderIds == null || orderIds.isEmpty()) {
            return Map.of();
        }
        return paymentRepository.findAllByOrderIdIn(orderIds).stream()
            .filter(payment -> payment.getPortonePaymentId() != null)
            .collect(Collectors.toMap(
                Payment::getOrderId,
                Payment::getPortonePaymentId,
                (existing, replacement) -> replacement
            ));
    }

    // 단건 주문 ID -> Optional<Long> (paymentId) 조회
    @Transactional(readOnly = true)
    public Optional<String> findPaymentIdByOrderId(Long orderId) {
        return paymentRepository.findIdByOrderId(orderId);
    }
}