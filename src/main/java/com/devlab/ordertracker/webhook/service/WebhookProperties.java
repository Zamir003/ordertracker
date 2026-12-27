package com.devlab.ordertracker.webhook.service;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.webhook")
record WebhookProperties(String paymentSecret, String shipmentSecret) {
}
