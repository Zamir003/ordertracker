package com.devlab.ordertracker.order.web;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record OrderItemRequest(
		@NotBlank @Size(max = 255) String productName,
		@NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal unitPrice,
		@NotNull @Min(1) @Max(10_000) Integer quantity) {
}
