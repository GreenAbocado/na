package com.na.project.infra.portone.client;

import com.na.project.domain.payment.port.PaymentGateway;
import com.na.project.domain.payment.port.PaymentGatewayResponse;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@Disabled("실제 PortOne API를 호출하므로 로컬에서 수동 실행만")
@SpringBootTest
class PortOneClientTest {

    @Autowired
    private PaymentGateway paymentGateway;

    private static final String PAYMENT_ID = "26test";

    @Test
    @DisplayName("PortOne 결제 조회 - 잔액부족으로 실패한 테스트 결제")
    void getPayment() {
        PaymentGatewayResponse response = paymentGateway.getPayment(PAYMENT_ID);

        System.out.println("status     : " + response.status());
        System.out.println("totalAmount: " + response.totalAmount());

        assertThat(response.id()).isEqualTo(PAYMENT_ID);
        assertThat(response.status()).isEqualTo("FAILED");
    }
}