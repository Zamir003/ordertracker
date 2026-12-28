package com.devlab.ordertracker.webhook.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

import com.devlab.ordertracker.webhook.domain.WebhookProvider;
import com.devlab.ordertracker.webhook.domain.WebhookStatus;

public record WebhookStatistics(Instant since, Map<WebhookProvider, ProviderStatistics> providers) {

	public record ProviderStatistics(long total, Map<WebhookStatus, Long> webhooksByStatus, BigDecimal successRate) {
	}

}
