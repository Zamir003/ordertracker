package com.devlab.ordertracker.webhook.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WebhookLogRepository extends JpaRepository<WebhookLog, Long>, JpaSpecificationExecutor<WebhookLog> {

	boolean existsByProviderAndEventId(WebhookProvider provider, String eventId);

}
