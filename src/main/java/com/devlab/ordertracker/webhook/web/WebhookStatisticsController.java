package com.devlab.ordertracker.webhook.web;

import com.devlab.ordertracker.webhook.service.WebhookStatistics;
import com.devlab.ordertracker.webhook.service.WebhookStatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard/webhooks")
@Tag(name = "Dashboard (admin)")
class WebhookStatisticsController {

	private final WebhookStatisticsService statisticsService;

	WebhookStatisticsController(WebhookStatisticsService statisticsService) {
		this.statisticsService = statisticsService;
	}

	@GetMapping
	@Operation(summary = "Summarize the webhooks received in the last days",
			description = "Admin only. The success rate is the percentage of PROCESSED among PROCESSED and FAILED, "
					+ "null if there are none. IGNORED and REJECTED do not affect it")
	WebhookStatistics summarize(@RequestParam(defaultValue = "30") @Min(1) @Max(365) int days) {
		return statisticsService.summarize(days);
	}

}
