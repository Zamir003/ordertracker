package com.devlab.ordertracker.order.web;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.devlab.ordertracker.order.OrderStatus;
import com.devlab.ordertracker.order.domain.Order;

record OrderResponse(Long id, Long userId, OrderStatus status, BigDecimal totalAmount, Instant createdAt,
		List<OrderItemResponse> items) {

	static OrderResponse from(Order order) {
		return new OrderResponse(order.getId(), order.getUserId(), order.getStatus(), order.getTotalAmount(),
				order.getCreatedAt(), order.getItems().stream().map(OrderItemResponse::from).toList());
	}

}
