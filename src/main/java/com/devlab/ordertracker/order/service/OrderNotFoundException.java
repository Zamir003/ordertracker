package com.devlab.ordertracker.order.service;

import com.devlab.ordertracker.common.ApiException;
import org.springframework.http.HttpStatus;

class OrderNotFoundException extends ApiException {

	OrderNotFoundException() {
		super(HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND", "Order not found");
	}

}
