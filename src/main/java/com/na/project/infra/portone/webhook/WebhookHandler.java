package com.na.project.infra.portone.webhook;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.na.project.domain.payment.entity.Payment;
import com.na.project.domain.payment.entity.PaymentStatus;
import com.na.project.domain.payment.port.PaymentGateway;
import com.na.project.domain.payment.port.PaymentGatewayResponse;
import com.na.project.domain.payment.service.PaymentCommandService;
import com.na.project.domain.payment.service.PaymentService;

import io.portone.sdk.server.webhook.Webhook;
import io.portone.sdk.server.webhook.WebhookTransactionCancelledCancelled;
import io.portone.sdk.server.webhook.WebhookTransactionPaid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebhookHandler {
	private final PaymentService paymentService;
	private final PaymentCommandService paymentCommandService;
	private final PaymentGateway paymentGateway;
	private final WebhookEventService webhookEventService;

	public void handle(String webhookId, Webhook webhook, String rawPayload) {
		String type = webhook.getClass().getSimpleName();
		Optional<WebhookEvent> saved = webhookEventService.saveIfNotDuplicate(webhookId, type, rawPayload);
		if (saved.isEmpty()) return;
		Long eventId = saved.get().getId();
		try {
			if (webhook instanceof WebhookTransactionPaid p) {
				handlePaid(eventId, p.getData().getPaymentId());
			} else if (webhook instanceof WebhookTransactionCancelledCancelled c) {
				handleCancel(eventId, c.getData().getPaymentId());
			} else {
				webhookEventService.markIgnored(eventId, "처리 대상 아님: " + type);
			}
		} catch (Exception e) {
			log.error("[Webhook] failed eventId={}", eventId, e);
			webhookEventService.markFailed(eventId, e.getMessage());
		}

	}

	private void handlePaid(Long eventId, String portonePaymentId) {
		PaymentGatewayResponse pg = paymentGateway.getPayment(portonePaymentId);
		if (!"PAID".equals(pg.status())) {
			webhookEventService.markIgnored(eventId, "PG 상태가 PAID가 아님: " + pg.status());
			return;
		}
		Payment payment = paymentService.findByPortonePaymentId(portonePaymentId);
		if (pg.totalAmount() != payment.getTotalAmount()) {
			webhookEventService.markFailed(eventId, "금액 불일치: db=" + payment.getTotalAmount() + ", pg=" + pg.totalAmount());
			return;
		}
		if (payment.getStatus() == PaymentStatus.IN_PROGRESS) {
			paymentCommandService.approve(payment.getId(), payment.getOrderId());
		}
		webhookEventService.markProcessed(eventId);
	}

	private void handleCancel(Long eventId, String portonePaymentId) {
		PaymentGatewayResponse pg = paymentGateway.getPayment(portonePaymentId);

		if (!"CANCELLED".equals(pg.status())) {
			webhookEventService.markIgnored(eventId, "PG 상태가 CANCELLED가 아님: " + pg.status());
			return;
		}
		Payment payment = paymentService.findByPortonePaymentId(portonePaymentId);

		if (payment.getStatus() == PaymentStatus.PAID) {
			paymentCommandService.fail(payment.getId(), payment.getOrderId());
		}
		webhookEventService.markProcessed(eventId);
	}



}
