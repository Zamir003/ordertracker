package com.devlab.ordertracker.webhook.service;

import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

import com.devlab.ordertracker.webhook.domain.WebhookLog;
import com.devlab.ordertracker.webhook.domain.WebhookLogRepository;
import com.devlab.ordertracker.webhook.domain.WebhookProvider;
import com.devlab.ordertracker.webhook.web.PaymentEventRequest;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@Service
public class WebhookService {

	private static final Logger log = LoggerFactory.getLogger(WebhookService.class);

	private final SignatureVerifier signatureVerifier;
	private final WebhookLogRepository logRepository;
	private final JsonMapper jsonMapper;
	private final Validator validator;
	private final WebhookProcessor processor;

	WebhookService(SignatureVerifier signatureVerifier, WebhookLogRepository logRepository, JsonMapper jsonMapper,
			Validator validator, WebhookProcessor processor) {
		this.signatureVerifier = signatureVerifier;
		this.logRepository = logRepository;
		this.jsonMapper = jsonMapper;
		this.validator = validator;
		this.processor = processor;
	}

	// İmza xam baytlara görə yoxlanır, JSON yalnız bundan sonra oxunur
	public void receivePayment(byte[] body, String signature) {
		if (!signatureVerifier.isValidPayment(body, signature)) {
			logRepository.save(WebhookLog.rejected(WebhookProvider.PAYMENT));
			log.warn("Payment webhook rejected: invalid signature");
			throw new InvalidSignatureException();
		}
		String payload = new String(body, StandardCharsets.UTF_8);
		PaymentEventRequest event = parse(payload);
		save(WebhookLog.received(WebhookProvider.PAYMENT, event.eventId(), event.type(), event.orderId(), payload),
				WebhookProvider.PAYMENT, event.eventId());
	}

	private void save(WebhookLog webhookLog, WebhookProvider provider, String eventId) {
		if (logRepository.existsByProviderAndEventId(provider, eventId)) {
			log.info("Duplicate {} webhook skipped", provider);
			return;
		}
		try {
			logRepository.saveAndFlush(webhookLog);
		}
		catch (DataIntegrityViolationException ex) {
			// Eyni hadisə eyni anda iki dəfə gəlsə, ikincisini bazadakı UNIQUE qaydası dayandırır
			if (!logRepository.existsByProviderAndEventId(provider, eventId)) {
				throw ex;
			}
			log.info("Duplicate {} webhook skipped", provider);
			return;
		}
		// Yazı artıq bazada təsdiqlənib, emal ayrı thread-də gedir və provayder onu gözləmir
		processor.process(webhookLog.getId());
	}

	private PaymentEventRequest parse(String payload) {
		PaymentEventRequest event;
		try {
			event = jsonMapper.readValue(payload, PaymentEventRequest.class);
		}
		catch (JacksonException ex) {
			log.warn("Payment webhook has a valid signature but unreadable JSON");
			throw new InvalidPayloadException("The payload is not valid JSON or has a wrong field type");
		}
		if (event == null) {
			throw new InvalidPayloadException("The payload must be a JSON object");
		}
		String errors = validator.validate(event).stream()
				.map(violation -> violation.getPropertyPath() + " " + violation.getMessage())
				.sorted()
				.collect(Collectors.joining(", "));
		if (!errors.isEmpty()) {
			log.warn("Payment webhook has a valid signature but invalid fields: {}", errors);
			throw new InvalidPayloadException(errors);
		}
		return event;
	}

}
