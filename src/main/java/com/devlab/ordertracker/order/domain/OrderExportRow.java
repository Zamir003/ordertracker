package com.devlab.ordertracker.order.domain;

import java.math.BigDecimal;
import java.time.Instant;

import com.devlab.ordertracker.order.OrderStatus;

/**
 * Export faylının bir sətri: sifarişin bir məhsulu.
 */
public record OrderExportRow(Long orderId, Long userId, OrderStatus status, Instant createdAt, String productName,
		BigDecimal unitPrice, int quantity) {

	public BigDecimal lineTotal() {
		return unitPrice.multiply(BigDecimal.valueOf(quantity));
	}

}
