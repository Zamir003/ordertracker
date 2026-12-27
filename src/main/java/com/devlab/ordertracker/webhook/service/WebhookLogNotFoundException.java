package com.devlab.ordertracker.webhook.service;

import com.devlab.ordertracker.common.ApiException;
import org.springframework.http.HttpStatus;

class WebhookLogNotFoundException extends ApiException {

	WebhookLogNotFoundException() {
		super(HttpStatus.NOT_FOUND, "WEBHOOK_LOG_NOT_FOUND", "Webhook log not found");
	}

}
