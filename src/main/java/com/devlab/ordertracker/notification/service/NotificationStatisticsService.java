package com.devlab.ordertracker.notification.service;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

@Service
public class NotificationStatisticsService {

	// Email-lərin ayrıca cədvəli yoxdur, vəziyyətləri Spring Modulith-in event cədvəlindən oxunur
	// Eyni cədvəldə webhook-lar da var, ona görə yalnız email göndərən listener-in yazıları sayılır
	private static final String COUNT_EMAILS = """
			select count(*) as total,
			       count(*) filter (where status = 'COMPLETED') as sent,
			       count(*) filter (where status = 'ABANDONED') as abandoned
			from event_publication
			where publication_date >= :since
			  and listener_id like :listener
			""";

	private final JdbcClient jdbcClient;

	NotificationStatisticsService(JdbcClient jdbcClient) {
		this.jdbcClient = jdbcClient;
	}

	public NotificationStatistics summarize(int days) {
		Instant since = Instant.now().minus(Duration.ofDays(days));
		return jdbcClient.sql(COUNT_EMAILS)
				.param("since", since.atOffset(ZoneOffset.UTC))
				.param("listener", OrderStatusListener.class.getName() + ".%")
				.query((row, rowNumber) -> {
					long total = row.getLong("total");
					long sent = row.getLong("sent");
					long abandoned = row.getLong("abandoned");
					return new NotificationStatistics(since, total, sent, total - sent - abandoned, abandoned);
				})
				.single();
	}

}
