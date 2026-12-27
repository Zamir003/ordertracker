package com.devlab.ordertracker.webhook.web;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PaymentEventRequest(
		@Schema(example = "evt_1001") @NotBlank @Size(max = 100) String eventId,
		@Schema(example = "payment.succeeded", description = "payment.succeeded or payment.failed")
		@NotBlank @Size(max = 50) String type,
		@Schema(example = "1") @NotNull Long orderId,
		@NotNull Instant occurredAt) {
}
