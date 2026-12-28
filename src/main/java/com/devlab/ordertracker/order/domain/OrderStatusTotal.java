package com.devlab.ordertracker.order.domain;

import java.math.BigDecimal;

import com.devlab.ordertracker.order.OrderStatus;

public record OrderStatusTotal(OrderStatus status, long count, BigDecimal amount) {
}
