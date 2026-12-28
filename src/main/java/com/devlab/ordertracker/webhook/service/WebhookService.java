package com.devlab.ordertracker.webhook.service;

import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

import com.devlab.ordertracker.webhook.domain.WebhookLog;
import com.devlab.ordertracker.webhook.domain.WebhookLogRepository;
import com.devlab.ordertracker.webhook.domain.WebhookProvider;
import com.devlab.ordertracker.webhook.web.WebhookEventRequest;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@Service
public class WebhookService {

	private static final Logger log = LoggerFactory.getLogger(WebhookService.class);

	private final SignatureVerifier signatureVerifier;
	private final WebhookLogRepository logRepository;
	private final JsonMapper jsonMapper;
	private final Validator validator;
	private final ApplicationEventPublisher eventPublisher;
	private final TransactionTemplate transaction;

	WebhookService(SignatureVerifier signatureVerifier, WebhookLogRepository logRepository, JsonMapper jsonMapper,
			Validator validator, ApplicationEventPublisher eventPublisher, TransactionTemplate transaction) {
		this.signatureVerifier = signatureVerifier;
		this.logRepository = logRepository;
		this.jsonMapper = jsonMapper;
		this.validator = validator;
		this.eventPublisher = eventPublisher;
		this.transaction = transaction;
	}

	// İmza xam baytlara görə yoxlanır, JSON yalnız bundan sonra oxunur
	public void receive(WebhookProvider provider, byte[] body, String signature) {
		if (!signatureVerifier.isValid(provider, body, signature)) {
			logRepository.save(WebhookLog.rejected(provider));
			log.warn("{} webhook rejected: invalid signature", provider);
			throw new InvalidSignatureException();
		}
		String payload = new String(body, StandardCharsets.UTF_8);
		WebhookEventRequest event = parse(provider, payload);
		save(WebhookLog.received(provider, event.eventId(), event.type(), event.orderId(), payload),
				provider, event.eventId());
	}

	private void save(WebhookLog webhookLog, WebhookProvider provider, String eventId) {
		if (logRepository.existsByProviderAndEventId(provider, eventId)) {
			log.info("Duplicate {} webhook skipped", provider);
			return;
		}
		try {
			// Jurnal və event bir tranzaksiyada yazılır, emal commit-dən sonra ayrı thread-də gedir
			transaction.executeWithoutResult(status -> {
				logRepository.saveAndFlush(webhookLog);
				eventPublisher.publishEvent(new WebhookReceived(webhookLog.getId()));
			});
		}
		catch (DataIntegrityViolationException ex) {
			// Eyni hadisə eyni anda iki dəfə gəlsə, ikincisini bazadakı UNIQUE qaydası dayandırır
			if (!logRepository.existsByProviderAndEventId(provider, eventId)) {
				throw ex;
			}
			log.info("Duplicate {} webhook skipped", provider);
		}
	}

	private WebhookEventRequest parse(WebhookProvider provider, String payload) {
		WebhookEventRequest event;
		try {
			event = jsonMapper.readValue(payload, WebhookEventRequest.class);
		}
		catch (JacksonException ex) {
			log.warn("{} webhook has a valid signature but unreadable JSON", provider);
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
			log.warn("{} webhook has a valid signature but invalid fields: {}", provider, errors);
			throw new InvalidPayloadException(errors);
		}
		return event;
	}

}
