package com.devlab.ordertracker.order.web;

import java.math.BigDecimal;
import java.time.Instant;

import com.devlab.ordertracker.order.OrderStatus;
import com.devlab.ordertracker.order.domain.Order;

record OrderSummaryResponse(Long id, Long userId, OrderStatus status, BigDecimal totalAmount, Instant createdAt) {

	static OrderSummaryResponse from(Order order) {
		return new OrderSummaryResponse(order.getId(), order.getUserId(), order.getStatus(), order.getTotalAmount(),
				order.getCreatedAt());
	}

}
