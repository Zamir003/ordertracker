package com.devlab.ordertracker.webhook.web;

import com.devlab.ordertracker.common.ApiException;
import org.springframework.http.HttpStatus;

class PayloadTooLargeException extends ApiException {

	PayloadTooLargeException() {
		super(HttpStatus.CONTENT_TOO_LARGE, "PAYLOAD_TOO_LARGE", "The webhook payload must be at most 64 KB");
	}

}
