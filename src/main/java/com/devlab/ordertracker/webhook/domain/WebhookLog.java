package com.devlab.ordertracker.webhook.domain;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "webhook_logs")
public class WebhookLog {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20, updatable = false)
	private WebhookProvider provider;

	@Column(length = 100, updatable = false)
	private String eventId;

	@Column(length = 50, updatable = false)
	private String eventType;

	@Column(updatable = false)
	private Long orderId;

	@Column(columnDefinition = "text", updatable = false)
	private String payload;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private WebhookStatus status;

	@CreationTimestamp
	@Column(nullable = false, updatable = false)
	private Instant receivedAt;

	private String reason;

	private Instant processedAt;

	protected WebhookLog() {
	}

	private WebhookLog(WebhookProvider provider, WebhookStatus status) {
		this.provider = provider;
		this.status = status;
	}

	public static WebhookLog received(WebhookProvider provider, String eventId, String eventType, Long orderId,
			String payload) {
		WebhookLog log = new WebhookLog(provider, WebhookStatus.RECEIVED);
		log.eventId = eventId;
		log.eventType = eventType;
		log.orderId = orderId;
		log.payload = payload;
		return log;
	}

	// Saxta sorğunun məzmunu saxlanılmır: onun event ID-si əsl hadisəni bloklaya, mətni isə bazanı doldura bilərdi
	public static WebhookLog rejected(WebhookProvider provider) {
		return new WebhookLog(provider, WebhookStatus.REJECTED);
	}

	public void complete(WebhookStatus result, String reason) {
		this.status = result;
		this.reason = reason;
		this.processedAt = Instant.now();
	}

	public Long getId() {
		return id;
	}

	public WebhookProvider getProvider() {
		return provider;
	}

	public String getEventType() {
		return eventType;
	}

	public Long getOrderId() {
		return orderId;
	}

	public String getEventId() {
		return eventId;
	}

	public String getPayload() {
		return payload;
	}

	public WebhookStatus getStatus() {
		return status;
	}

	public String getReason() {
		return reason;
	}

	public Instant getReceivedAt() {
		return receivedAt;
	}

	public Instant getProcessedAt() {
		return processedAt;
	}

}
