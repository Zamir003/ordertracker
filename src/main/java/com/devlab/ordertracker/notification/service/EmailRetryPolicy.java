package com.devlab.ordertracker.notification.service;

import com.devlab.ordertracker.order.OrderStatusChanged;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.modulith.events.AbandonPolicy;
import org.springframework.modulith.events.EventPublication;
import org.springframework.stereotype.Component;

/**
 * Email-dən nə vaxt əl çəkildiyini müəyyən edir. Əl çəkilən event tətbiq yenidən başlayanda da göndərilmir.
 */
@Component
class EmailRetryPolicy implements AbandonPolicy {

	private static final Logger log = LoggerFactory.getLogger(EmailRetryPolicy.class);

	private final int maxAttempts;

	EmailRetryPolicy(NotificationProperties properties) {
		this.maxAttempts = properties.retry().maxAttempts();
	}

	@Override
	public Decision shouldAbandon(EventPublication publication) {
		// Webhook event-ləri də eyni cədvəldədir, onlara bu limit aid deyil
		if (!(publication.getEvent() instanceof OrderStatusChanged event)
				|| publication.getCompletionAttempts() < maxAttempts) {
			return Decision.DEFAULT;
		}
		log.error("Giving up on the email for order {}, status {} after {} attempts", event.orderId(),
				event.toStatus(), publication.getCompletionAttempts());
		return Decision.ABANDON;
	}

}
