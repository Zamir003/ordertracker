package com.devlab.ordertracker.notification.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Component;

@Component
class TestEmailRunner implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(TestEmailRunner.class);

	private final EmailSender emailSender;

	TestEmailRunner(EmailSender emailSender) {
		this.emailSender = emailSender;
	}

	// Mailpit işləmirsə, tətbiq yenə də başlamalıdır, ona görə xəta yalnız loga yazılır
	@Override
	public void run(ApplicationArguments args) {
		try {
			emailSender.send("test@example.com", "Test", "Hello from OrderTracker");
			log.info("Test email sent");
		}
		catch (MailException ex) {
			log.warn("Test email could not be sent, is Mailpit running?", ex);
		}
	}

}
