package com.devlab.ordertracker.order.web;

import com.devlab.ordertracker.order.service.OrderStatistics;
import com.devlab.ordertracker.order.service.OrderStatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard/orders")
@Tag(name = "Dashboard (admin)")
class OrderStatisticsController {

	private final OrderStatisticsService statisticsService;

	OrderStatisticsController(OrderStatisticsService statisticsService) {
		this.statisticsService = statisticsService;
	}

	@GetMapping
	@Operation(summary = "Summarize the orders created in the last days",
			description = "Admin only. Revenue is the total of the PAID, SHIPPED and DELIVERED orders")
	OrderStatistics summarize(@RequestParam(defaultValue = "30") @Min(1) @Max(365) int days) {
		return statisticsService.summarize(days);
	}

}
