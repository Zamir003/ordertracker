package com.devlab.ordertracker.notification.service;

import com.devlab.ordertracker.order.OrderStatusChanged;
import org.springframework.modulith.events.FailedEventPublications;
import org.springframework.modulith.events.ResubmissionOptions;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
class EmailRetryScheduler {

	private static final ResubmissionOptions EMAILS_ONLY = ResubmissionOptions.defaults()
			.withFilter(publication -> publication.getEvent() instanceof OrderStatusChanged);

	private final FailedEventPublications failedEvents;

	EmailRetryScheduler(FailedEventPublications failedEvents) {
		this.failedEvents = failedEvents;
	}

	// Limit əvvəlcə yoxlanır: Modulith uğursuzluq anında cəhd sayını bir əskik görür və artıq bir email göndərərdi
	@Scheduled(initialDelayString = "${app.notification.retry.interval}",
			fixedDelayString = "${app.notification.retry.interval}")
	void retryFailedEmails() {
		failedEvents.applyAbandonPolicy();
		failedEvents.resubmit(EMAILS_ONLY);
	}

}
