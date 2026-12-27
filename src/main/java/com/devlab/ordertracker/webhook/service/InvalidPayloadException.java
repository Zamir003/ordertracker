package com.devlab.ordertracker.webhook.service;

import com.devlab.ordertracker.common.ApiException;
import org.springframework.http.HttpStatus;

class InvalidPayloadException extends ApiException {

	InvalidPayloadException(String message) {
		super(HttpStatus.BAD_REQUEST, "INVALID_WEBHOOK_PAYLOAD", message);
	}

}
