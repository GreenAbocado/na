package com.na.project.domain.payment.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.na.project.domain.payment.dto.PaymentResponse;
import com.na.project.domain.payment.entity.Payment;
import com.na.project.domain.payment.port.OrderPaymentInfo;
import com.na.project.domain.payment.port.OrderPaymentPort;
import com.na.project.domain.payment.repository.PaymentRepository;
import com.na.project.global.exception.CustomException;
import com.na.project.global.exception.ErrorCode;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    private static final Long ORDER_ID = 10L;
    private static final Long MEMBER_ID = 100L;
    private static final int AMOUNT = 1000;

    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private OrderPaymentPort orderPaymentPort;

    @InjectMocks
    private PaymentService paymentService;

    private Payment payment;
    private String portonePaymentId;

    @BeforeEach
    void setUp() {
        payment = Payment.create(ORDER_ID, AMOUNT);
        portonePaymentId = payment.getPortonePaymentId();
    }

    @Test
    @DisplayName("본인 결제 조회 → 결제 정보 반환")
    void getMyPayment_success() {
        given(paymentRepository.findByPortonePaymentId(portonePaymentId)).willReturn(Optional.of(payment));
        given(orderPaymentPort.getPaymentInfo(ORDER_ID))
                .willReturn(new OrderPaymentInfo(ORDER_ID, MEMBER_ID, AMOUNT, "PENDING"));

        PaymentResponse response = paymentService.getMyPayment(MEMBER_ID, portonePaymentId);

        assertThat(response.portonePaymentId()).isEqualTo(portonePaymentId);
        assertThat(response.orderId()).isEqualTo(ORDER_ID);
        assertThat(response.totalAmount()).isEqualTo(AMOUNT);
        assertThat(response.status()).isEqualTo("IN_PROGRESS");
        assertThat(response.paidAt()).isNull();
    }

    @Test
    @DisplayName("없는 결제 조회 → PAYMENT_NOT_FOUND")
    void getMyPayment_notFound() {
        given(paymentRepository.findByPortonePaymentId("pay_none")).willReturn(Optional.empty());

        assertThatThrownBy(() -> paymentService.getMyPayment(MEMBER_ID, "pay_none"))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.PAYMENT_NOT_FOUND);
    }

    @Test
    @DisplayName("다른 회원의 결제 조회 → FORBIDDEN_PAYMENT")
    void getMyPayment_otherMember() {
        given(paymentRepository.findByPortonePaymentId(portonePaymentId)).willReturn(Optional.of(payment));
        given(orderPaymentPort.getPaymentInfo(ORDER_ID))
                .willReturn(new OrderPaymentInfo(ORDER_ID, MEMBER_ID, AMOUNT, "PENDING"));

        assertThatThrownBy(() -> paymentService.getMyPayment(999L, portonePaymentId))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.FORBIDDEN_PAYMENT);
    }
}