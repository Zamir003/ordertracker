package com.devlab.ordertracker.order.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

import com.devlab.ordertracker.order.OrderStatus;

public record OrderStatistics(Instant since, long totalOrders, Map<OrderStatus, Long> ordersByStatus,
		BigDecimal revenue) {
}
