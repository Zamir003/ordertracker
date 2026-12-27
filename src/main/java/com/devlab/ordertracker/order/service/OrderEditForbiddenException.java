package com.devlab.ordertracker.order.service;

import com.devlab.ordertracker.common.ApiException;
import org.springframework.http.HttpStatus;

class OrderEditForbiddenException extends ApiException {

	OrderEditForbiddenException() {
		super(HttpStatus.FORBIDDEN, "ORDER_EDIT_FORBIDDEN", "Only the owner can edit an order");
	}

}
