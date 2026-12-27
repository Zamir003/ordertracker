package com.devlab.ordertracker.webhook.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WebhookLogRepository extends JpaRepository<WebhookLog, Long> {

	boolean existsByProviderAndEventId(WebhookProvider provider, String eventId);

	Page<WebhookLog> findByStatus(WebhookStatus status, Pageable pageable);

}
