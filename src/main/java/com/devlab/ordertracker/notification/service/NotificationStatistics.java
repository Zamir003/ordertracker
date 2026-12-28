package com.devlab.ordertracker.notification.service;

import java.time.Instant;

public record NotificationStatistics(Instant since, long total, long sent, long pending, long abandoned) {
}
