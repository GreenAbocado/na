package com.na.project.infra.webhook;

import org.springframework.data.jpa.repository.JpaRepository;

// 멱등성 체크를 위한 exitsByWebhookId
public interface WebhookEventRepository extends JpaRepository<WebhookEvent, Long> {
	boolean existsByWebhookId(String webhookId);
}
