package com.devlab.ordertracker.webhook.web;

import java.time.Instant;

import com.devlab.ordertracker.webhook.domain.WebhookLog;
import com.devlab.ordertracker.webhook.domain.WebhookProvider;
import com.devlab.ordertracker.webhook.domain.WebhookStatus;

record WebhookLogSummaryResponse(Long id, WebhookProvider provider, String eventId, String eventType, Long orderId,
		WebhookStatus status, Integer responseStatus, String reason, Instant receivedAt, Instant processedAt) {

	static WebhookLogSummaryResponse from(WebhookLog log) {
		return new WebhookLogSummaryResponse(log.getId(), log.getProvider(), log.getEventId(), log.getEventType(),
				log.getOrderId(), log.getStatus(), log.getResponseStatus(), log.getReason(), log.getReceivedAt(),
				log.getProcessedAt());
	}

}
