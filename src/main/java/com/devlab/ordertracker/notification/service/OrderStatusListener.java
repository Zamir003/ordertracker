package com.devlab.ordertracker.notification.service;

import java.util.Optional;

import com.devlab.ordertracker.order.OrderStatusChanged;
import com.devlab.ordertracker.user.UserEmailFinder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
class OrderStatusListener {

	private static final Logger log = LoggerFactory.getLogger(OrderStatusListener.class);

	private final UserEmailFinder userEmailFinder;
	private final EmailSender emailSender;

	OrderStatusListener(UserEmailFinder userEmailFinder, EmailSender emailSender) {
		this.userEmailFinder = userEmailFinder;
		this.emailSender = emailSender;
	}

	// Yalnız commit-dən sonra işləyir ki, geri qaytarılan dəyişiklik üçün email getməsin
	@Async
	@TransactionalEventListener
	public void onStatusChanged(OrderStatusChanged event) {
		Optional<OrderEmail> email = OrderEmail.forStatus(event.toStatus(), event.orderId());
		if (email.isEmpty()) {
			return;
		}
		Optional<String> address = userEmailFinder.findEmail(event.userId());
		if (address.isEmpty()) {
			log.warn("No email sent for order {}: user {} not found", event.orderId(), event.userId());
			return;
		}
		send(address.get(), email.get(), event);
	}

	private void send(String address, OrderEmail email, OrderStatusChanged event) {
		try {
			emailSender.send(address, email.subject(), email.text());
			log.info("Email sent for order {}, status {}", event.orderId(), event.toStatus());
		}
		catch (MailException ex) {
			log.error("Email for order {}, status {} could not be sent", event.orderId(), event.toStatus(), ex);
		}
	}

}
