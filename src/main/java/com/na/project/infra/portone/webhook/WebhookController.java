package com.na.project.infra.portone.webhook;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import io.portone.sdk.server.errors.WebhookVerificationException;
import io.portone.sdk.server.webhook.Webhook;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequiredArgsConstructor
@Slf4j
public class WebhookController {

	private final PortOneWebhookVerifier portOneWebhookVerifier;
	private final WebhookHandler webhookHandler;

	@PostMapping("/payments/webhook")
	public ResponseEntity<Void> handlePortOneWebhook(
		@RequestHeader("webhook-id") String webhookId,
		@RequestHeader("webhook-timestamp") String webhookTimestamp,
		@RequestHeader("webhook-signature") String webhookSignature,
		@RequestBody String body) {

		log.info("[Webhook] received id={} timestamp={}", webhookId, webhookTimestamp);

		Webhook webhook;
		try {
			webhook = portOneWebhookVerifier.verify(body, webhookId, webhookSignature, webhookTimestamp);
		} catch (WebhookVerificationException e) {
			log.warn("[Webhook] verification failed id={} reason={}", webhookId, e.getMessage());
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		webhookHandler.handle(webhookId, webhook, body);
		return ResponseEntity.ok().build();
	}
}