package com.devlab.ordertracker.order.service;

import com.devlab.ordertracker.common.ApiException;
import org.springframework.http.HttpStatus;

class OrderNotCancellableException extends ApiException {

	OrderNotCancellableException() {
		super(HttpStatus.CONFLICT, "ORDER_NOT_CANCELLABLE", "Only an unpaid order can be cancelled");
	}

}
