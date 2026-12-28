package com.devlab.ordertracker.notification.service;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.notification")
record NotificationProperties(String from, Retry retry) {

	// maxAttempts ilk göndərməni də sayır
	record Retry(Duration interval, int maxAttempts) {
	}

}
