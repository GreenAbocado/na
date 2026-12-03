package com.na.project.infra.portone.webhook;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.na.project.global.exception.CustomException;
import com.na.project.global.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class WebhookEventService {
	private final WebhookEventRepository webhookEventRepository;

	// webhookId 조회해서 중복이 아니라면 RECEIVED 상태로 저장,
	// 중복이면 Optional.empty()를 리턴하고 호출부가 이를 받으면 200 OK 응답
	public Optional<WebhookEvent> saveIfNotDuplicate(String webhookId, String type, String payload) {
		if (webhookEventRepository.existsByWebhookId(webhookId)) {
			return Optional.empty();
		}
		return Optional.of(webhookEventRepository.save(new WebhookEvent(webhookId, type, payload)));
	}

	private WebhookEvent load(Long eventId) {
		return webhookEventRepository.findById(eventId)
			.orElseThrow(() -> new CustomException(ErrorCode.WEBHOOK_EVENT_NOT_FOUND));
	}

	public void markProcessed(Long eventId) {
		load(eventId).markAsProcessed();
	}

	public void markIgnored(Long eventId, String reason) {
		load(eventId).markAsIgnored(reason);
	}

	public void markFailed(Long eventId, String reason) {
		load(eventId).markAsFailed(reason);
	}



}
