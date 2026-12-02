package com.na.project.domain.payment.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.na.project.domain.payment.entity.Payment;
import com.na.project.domain.payment.entity.PaymentStatus;
import com.na.project.domain.payment.entity.Refund;
import com.na.project.domain.payment.port.OrderPaymentPort;
import com.na.project.domain.payment.repository.PaymentRepository;
import com.na.project.domain.payment.repository.RefundRepository;
import com.na.project.global.exception.CustomException;
import com.na.project.global.exception.ErrorCode;

@ExtendWith(MockitoExtension.class)
class RefundCommandServiceTest {

	@Mock
	PaymentRepository paymentRepository;
	@Mock
	RefundRepository refundRepository;
	@Mock
	OrderPaymentPort orderPaymentPort;
	@InjectMocks
	RefundCommandService refundCommandService;

	private Payment payment;

	@BeforeEach
	void setUp() {
		payment = Payment.create(10L, 5000);
		ReflectionTestUtils.setField(payment, "id", 100L);
		ReflectionTestUtils.setField(payment, "status", PaymentStatus.PAID);
	}

	@Test
	@DisplayName("PAID 결제면 REFUNDED로 바꾸고, 환불 이력을 저장하고, 주문 취소를 요청한다")
	void completeRefund_success() {
		given(paymentRepository.findById(100L)).willReturn(Optional.of(payment));
		given(refundRepository.save(any(Refund.class))).willAnswer(inv -> inv.getArgument(0));

		Refund refund = refundCommandService.completeRefund(100L, "단순 변심");

		assertThat(payment.getStatus()).isEqualTo(PaymentStatus.REFUNDED);
		assertThat(refund.getReason()).isEqualTo("단순 변심");
		assertThat(refund.getRefundedAt()).isNotNull();
		verify(orderPaymentPort).cancelByRefund(10L);
	}

	@Test
	@DisplayName("PAID가 아닌 결제면 INVALID_PAYMENT_STATUS이고 이력 저장·주문 취소를 하지 않는다")
	void completeRefund_invalidStatus() {
		ReflectionTestUtils.setField(payment, "status", PaymentStatus.IN_PROGRESS);
		given(paymentRepository.findById(100L)).willReturn(Optional.of(payment));

		assertThatThrownBy(() -> refundCommandService.completeRefund(100L, "단순 변심"))
			.isInstanceOf(CustomException.class)
			.extracting("errorCode").isEqualTo(ErrorCode.INVALID_PAYMENT_STATUS);

		verify(refundRepository, never()).save(any());
		verify(orderPaymentPort, never()).cancelByRefund(any());
	}

	@Test
	@DisplayName("결제가 없으면 PAYMENT_NOT_FOUND")
	void completeRefund_notFound() {
		given(paymentRepository.findById(100L)).willReturn(Optional.empty());

		assertThatThrownBy(() -> refundCommandService.completeRefund(100L, "단순 변심"))
			.isInstanceOf(CustomException.class)
			.extracting("errorCode").isEqualTo(ErrorCode.PAYMENT_NOT_FOUND);
	}
}