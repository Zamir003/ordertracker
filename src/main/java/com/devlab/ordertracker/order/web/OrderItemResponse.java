package com.devlab.ordertracker.order.web;

import java.math.BigDecimal;

import com.devlab.ordertracker.order.domain.OrderItem;

record OrderItemResponse(Long id, String productName, BigDecimal unitPrice, int quantity, BigDecimal lineTotal) {

	static OrderItemResponse from(OrderItem item) {
		return new OrderItemResponse(item.getId(), item.getProductName(), item.getUnitPrice(), item.getQuantity(),
				item.getLineTotal());
	}

}
