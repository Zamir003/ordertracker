package com.devlab.ordertracker.webhook.web;

import java.time.LocalDate;

import com.devlab.ordertracker.webhook.domain.WebhookStatus;
import com.devlab.ordertracker.webhook.service.WebhookLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.web.PagedModel;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/webhook-logs")
@Tag(name = "Webhook logs (admin)")
class WebhookLogController {

	private final WebhookLogService logService;

	WebhookLogController(WebhookLogService logService) {
		this.logService = logService;
	}

	@GetMapping
	@Operation(summary = "List webhook logs, newest first",
			description = "Admin only. Can be filtered by status and by the date received. "
					+ "Dates are in UTC, format 2026-12-28, both days are included. The payload is not included")
	PagedModel<WebhookLogSummaryResponse> list(@RequestParam(required = false) WebhookStatus status,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
			@RequestParam(defaultValue = "0") @Min(0) int page,
			@RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
		return new PagedModel<>(logService.list(status, from, to, page, size)
				.map(WebhookLogSummaryResponse::from));
	}

	@GetMapping("/{id}")
	@Operation(summary = "Get a webhook log with its payload",
			description = "Admin only. For REJECTED logs the payload and event fields are null. "
					+ "Returns 404 if the log does not exist")
	WebhookLogResponse get(@PathVariable Long id) {
		return WebhookLogResponse.from(logService.get(id));
	}

}
