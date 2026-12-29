package com.devlab.ordertracker.order.domain;

import java.time.Instant;

import com.devlab.ordertracker.order.OrderStatus;

/**
 * Export faylının bir sətri: sifarişin bir status dəyişikliyi. Birinci dəyişiklikdə fromStatus boşdur (null).
 */
public record OrderStatusHistoryExportRow(Long orderId, OrderStatus fromStatus, OrderStatus toStatus,
		Instant changedAt) {
}
