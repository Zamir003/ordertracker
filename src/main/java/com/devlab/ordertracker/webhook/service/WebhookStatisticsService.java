package com.devlab.ordertracker.webhook.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.devlab.ordertracker.webhook.domain.WebhookLogRepository;
import com.devlab.ordertracker.webhook.domain.WebhookProvider;
import com.devlab.ordertracker.webhook.domain.WebhookStatus;
import com.devlab.ordertracker.webhook.domain.WebhookStatusCount;
import com.devlab.ordertracker.webhook.service.WebhookStatistics.ProviderStatistics;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WebhookStatisticsService {

	private final WebhookLogRepository logRepository;

	WebhookStatisticsService(WebhookLogRepository logRepository) {
		this.logRepository = logRepository;
	}

	@Transactional(readOnly = true)
	public WebhookStatistics summarize(int days) {
		Instant since = Instant.now().minus(Duration.ofDays(days));
		List<WebhookStatusCount> rows = logRepository.countByStatusSince(since);
		Map<WebhookProvider, ProviderStatistics> providers = new EnumMap<>(WebhookProvider.class);
		for (WebhookProvider provider : WebhookProvider.values()) {
			providers.put(provider, summarize(provider, rows));
		}
		return new WebhookStatistics(since, providers);
	}

	private static ProviderStatistics summarize(WebhookProvider provider, List<WebhookStatusCount> rows) {
		Map<WebhookStatus, Long> counts = new EnumMap<>(WebhookStatus.class);
		for (WebhookStatus status : WebhookStatus.values()) {
			counts.put(status, 0L);
		}
		long total = 0;
		for (WebhookStatusCount row : rows) {
			if (row.provider() == provider) {
				counts.put(row.status(), row.count());
				total += row.count();
			}
		}
		return new ProviderStatistics(total, counts,
				successRate(counts.get(WebhookStatus.PROCESSED), counts.get(WebhookStatus.FAILED)));
	}

	// Emal olunan webhook yoxdursa faiz də yoxdur (null): 0 yazılsaydı, hamısı uğursuz olub kimi görünərdi
	private static BigDecimal successRate(long processed, long failed) {
		long finished = processed + failed;
		if (finished == 0) {
			return null;
		}
		return BigDecimal.valueOf(processed * 100).divide(BigDecimal.valueOf(finished), 1, RoundingMode.HALF_UP);
	}

}
