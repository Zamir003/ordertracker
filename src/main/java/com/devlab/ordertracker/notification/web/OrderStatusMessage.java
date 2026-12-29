package com.devlab.ordertracker.notification.web;

import java.time.Instant;

import com.devlab.ordertracker.order.OrderStatus;
import com.devlab.ordertracker.order.OrderStatusChanged;

/**
 * WebSocket ilə göndərilən status yeniliyi. Mesajlar tərs sıra ilə çata bilər, ən yenisi changedAt ilə tapılır.
 */
record OrderStatusMessage(Long orderId, OrderStatus fromStatus, OrderStatus toStatus, Instant changedAt) {

	static OrderStatusMessage from(OrderStatusChanged event) {
		return new OrderStatusMessage(event.orderId(), event.fromStatus(), event.toStatus(), event.changedAt());
	}

}
