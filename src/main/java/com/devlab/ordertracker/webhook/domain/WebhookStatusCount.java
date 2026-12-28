package com.devlab.ordertracker.webhook.domain;

public record WebhookStatusCount(WebhookProvider provider, WebhookStatus status, long count) {
}
