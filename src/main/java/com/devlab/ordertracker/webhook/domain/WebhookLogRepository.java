package com.devlab.ordertracker.webhook.domain;

import org.springframework.data.jpa.repository.JpaRepository;

public interface WebhookLogRepository extends JpaRepository<WebhookLog, Long> {

	boolean existsByProviderAndEventId(WebhookProvider provider, String eventId);

}
