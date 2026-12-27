package com.devlab.ordertracker.order.web;

import java.time.Instant;

import com.devlab.ordertracker.order.OrderStatus;
import com.devlab.ordertracker.order.domain.OrderStatusHistory;

record OrderStatusHistoryResponse(OrderStatus fromStatus, OrderStatus toStatus, Instant changedAt) {

	static OrderStatusHistoryResponse from(OrderStatusHistory history) {
		return new OrderStatusHistoryResponse(history.getFromStatus(), history.getToStatus(), history.getChangedAt());
	}

}
