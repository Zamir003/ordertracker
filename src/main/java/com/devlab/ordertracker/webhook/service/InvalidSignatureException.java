package com.devlab.ordertracker.webhook.service;

import com.devlab.ordertracker.common.ApiException;
import org.springframework.http.HttpStatus;

class InvalidSignatureException extends ApiException {

	InvalidSignatureException() {
		super(HttpStatus.UNAUTHORIZED, "INVALID_SIGNATURE", "The webhook signature is missing or invalid");
	}

}
