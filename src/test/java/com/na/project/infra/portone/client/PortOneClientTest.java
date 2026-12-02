package com.na.project.infra.portone.client;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.na.project.domain.payment.port.PaymentGateway;
import com.na.project.domain.payment.port.PaymentGatewayResponse;

@Disabled("실제 PortOne API를 호출하므로 로컬에서 수동 실행만")
@SpringBootTest
class PortOneClientTest {

    @Autowired
    private PaymentGateway paymentGateway;

    private static final String FAILED_PAYMENT_ID = "26test"; // 잔액부족으로 실패한 결제
    private static final String PAID_PAYMENT_ID = "1";        // 1,000원 결제 성공 건

    @Test
    @DisplayName("PortOne 결제 조회 - 잔액부족으로 실패한 테스트 결제")
    void getFailedPayment() {
        PaymentGatewayResponse response = paymentGateway.getPayment(FAILED_PAYMENT_ID);

        System.out.println("status     : " + response.status());
        System.out.println("totalAmount: " + response.totalAmount());

        assertThat(response.id()).isEqualTo(FAILED_PAYMENT_ID);
        assertThat(response.status()).isEqualTo("FAILED");
    }

    @Test
    @DisplayName("PortOne 결제 조회 - 결제 성공 건 (cancelPayment 실행 후에는 CANCELLED로 바뀜)")
    void getPaidPayment() {
        PaymentGatewayResponse response = paymentGateway.getPayment(PAID_PAYMENT_ID);

        System.out.println("status     : " + response.status());
        System.out.println("totalAmount: " + response.totalAmount());

        assertThat(response.status()).isEqualTo("PAID");
        assertThat(response.totalAmount()).isEqualTo(1000);
    }

    @Test
    @DisplayName("PortOne 결제 취소 - 결제 성공 건 (한 번만 실행 가능)")
    void cancelPayment() {
        paymentGateway.cancelPayment(PAID_PAYMENT_ID, "테스트 취소", UUID.randomUUID().toString());

        PaymentGatewayResponse response = paymentGateway.getPayment(PAID_PAYMENT_ID);
        System.out.println("취소 후 status: " + response.status());

        assertThat(response.status()).isEqualTo("CANCELLED");
    }
}