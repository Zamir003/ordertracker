package com.devlab.ordertracker.notification.web;

import com.devlab.ordertracker.notification.service.NotificationStatistics;
import com.devlab.ordertracker.notification.service.NotificationStatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard/notifications")
@Tag(name = "Dashboard (admin)")
class NotificationStatisticsController {

	private final NotificationStatisticsService statisticsService;

	NotificationStatisticsController(NotificationStatisticsService statisticsService) {
		this.statisticsService = statisticsService;
	}

	@GetMapping
	@Operation(summary = "Summarize the emails created in the last days",
			description = "Admin only. Pending emails are waiting to be sent or retried, "
					+ "abandoned emails reached the attempt limit")
	NotificationStatistics summarize(@RequestParam(defaultValue = "30") @Min(1) @Max(365) int days) {
		return statisticsService.summarize(days);
	}

}
