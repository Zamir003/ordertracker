package com.devlab.ordertracker.notification.service;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.notification")
record NotificationProperties(String from) {
}
