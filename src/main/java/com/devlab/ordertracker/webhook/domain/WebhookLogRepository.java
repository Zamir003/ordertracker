package com.devlab.ordertracker.webhook.domain;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface WebhookLogRepository extends JpaRepository<WebhookLog, Long>, JpaSpecificationExecutor<WebhookLog> {

	boolean existsByProviderAndEventId(WebhookProvider provider, String eventId);

	@Query("""
			select new com.devlab.ordertracker.webhook.domain.WebhookStatusCount(w.provider, w.status, count(w))
			from WebhookLog w
			where w.receivedAt >= :since
			group by w.provider, w.status""")
	List<WebhookStatusCount> countByStatusSince(Instant since);

}
