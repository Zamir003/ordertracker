package com.devlab.ordertracker.order.service;

import com.devlab.ordertracker.common.ApiException;
import org.springframework.http.HttpStatus;

class OrderNotEditableException extends ApiException {

	OrderNotEditableException() {
		super(HttpStatus.CONFLICT, "ORDER_NOT_EDITABLE", "Only an order that is pending payment can be edited");
	}

}
