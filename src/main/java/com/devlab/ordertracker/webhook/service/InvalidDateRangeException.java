package com.devlab.ordertracker.webhook.service;

import com.devlab.ordertracker.common.ApiException;
import org.springframework.http.HttpStatus;

class InvalidDateRangeException extends ApiException {

	InvalidDateRangeException() {
		super(HttpStatus.BAD_REQUEST, "INVALID_DATE_RANGE", "The 'from' date must not be after the 'to' date");
	}

}
