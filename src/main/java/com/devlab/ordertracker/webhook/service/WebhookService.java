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
import org.springframework.http.HttpStatus;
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
			logRepository.save(WebhookLog.rejected(provider, HttpStatus.UNAUTHORIZED.value()));
			log.warn("{} webhook rejected: invalid signature", provider);
			throw new InvalidSignatureException();
		}
		String payload = new String(body, StandardCharsets.UTF_8);
		WebhookEventRequest event = parseOrLogInvalid(provider, payload);
		save(provider, event, payload);
	}

	private void save(WebhookProvider provider, WebhookEventRequest event, String payload) {
		if (logRepository.existsOriginal(provider, event.eventId())) {
			saveDuplicate(provider, event, payload);
			return;
		}
		try {
			// Jurnal və event bir tranzaksiyada yazılır, emal commit-dən sonra ayrı thread-də gedir
			transaction.executeWithoutResult(status -> {
				WebhookLog webhookLog = logRepository.saveAndFlush(WebhookLog.received(provider, event.eventId(),
						event.type(), event.orderId(), payload, HttpStatus.ACCEPTED.value()));
				eventPublisher.publishEvent(new WebhookReceived(webhookLog.getId()));
			});
		}
		catch (DataIntegrityViolationException ex) {
			// Eyni hadisə eyni anda iki dəfə gəlsə, ikincisini bazadakı UNIQUE qaydası dayandırır
			if (!logRepository.existsOriginal(provider, event.eventId())) {
				throw ex;
			}
			saveDuplicate(provider, event, payload);
		}
	}

	private void saveDuplicate(WebhookProvider provider, WebhookEventRequest event, String payload) {
		logRepository.save(WebhookLog.duplicate(provider, event.eventId(), event.type(), event.orderId(), payload,
				HttpStatus.ACCEPTED.value()));
		log.info("Duplicate {} webhook skipped", provider);
	}

	private WebhookEventRequest parseOrLogInvalid(WebhookProvider provider, String payload) {
		try {
			return parse(provider, payload);
		}
		catch (InvalidPayloadException ex) {
			logRepository.save(WebhookLog.invalid(provider, payload, ex.getMessage(), HttpStatus.BAD_REQUEST.value()));
			throw ex;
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
