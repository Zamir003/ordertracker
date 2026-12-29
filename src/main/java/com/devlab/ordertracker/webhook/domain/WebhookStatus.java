package com.devlab.ordertracker.webhook.domain;

public enum WebhookStatus {

	REJECTED,
	INVALID,
	DUPLICATE,
	RECEIVED,
	PROCESSED,
	IGNORED,
	FAILED

}
