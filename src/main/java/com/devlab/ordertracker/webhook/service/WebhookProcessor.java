package com.devlab.ordertracker.webhook.service;

import java.time.Duration;
import java.util.Optional;

import com.devlab.ordertracker.order.OrderStatus;
import com.devlab.ordertracker.order.OrderStatusUpdater;
import com.devlab.ordertracker.webhook.domain.WebhookLog;
import com.devlab.ordertracker.webhook.domain.WebhookLogRepository;
import com.devlab.ordertracker.webhook.domain.WebhookProvider;
import com.devlab.ordertracker.webhook.domain.WebhookStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.support.TransactionTemplate;

@Component
class WebhookProcessor {

	private static final Logger log = LoggerFactory.getLogger(WebhookProcessor.class);
	private static final int MAX_ATTEMPTS = 3;
	private static final Duration RETRY_DELAY = Duration.ofMillis(100);

	private final WebhookLogRepository logRepository;
	private final OrderStatusUpdater orderStatusUpdater;
	private final TransactionTemplate transaction;

	WebhookProcessor(WebhookLogRepository logRepository, OrderStatusUpdater orderStatusUpdater,
			TransactionTemplate transaction) {
		this.logRepository = logRepository;
		this.orderStatusUpdater = orderStatusUpdater;
		this.transaction = transaction;
	}

	// Sifariş və jurnal bir tranzaksiyada dəyişir. Xəta olsa hər ikisi geri qayıdır, FAILED isə ayrıca yazılır
	@Async
	@TransactionalEventListener
	public void process(WebhookReceived event) {
		Long logId = event.logId();
		try {
			updateOrderWithRetry(logId);
		}
		catch (OptimisticLockingFailureException ex) {
			log.warn("Webhook {} failed: the order was changed by another operation", logId);
			fail(logId, "The order was changed by another operation at the same time");
		}
		catch (RuntimeException ex) {
			log.error("Webhook {} failed", logId, ex);
			fail(logId, "Unexpected error, see the application log");
		}
	}

	// Hər cəhd yeni tranzaksiyadır ki, sifariş bazadan təzədən oxunsun. Sonuncu cəhdin xətası yuxarı ötürülür
	private void updateOrderWithRetry(Long logId) {
		for (int attempt = 1;; attempt++) {
			try {
				Optional<WebhookLog> completed = transaction.execute(status -> updateOrder(find(logId)));
				completed.ifPresent(WebhookProcessor::logResult);
				return;
			}
			catch (OptimisticLockingFailureException ex) {
				if (attempt >= MAX_ATTEMPTS || !pauseBeforeRetry()) {
					throw ex;
				}
				log.info("Retrying webhook {} after attempt {}: the order was changed by another operation", logId,
						attempt);
			}
		}
	}

	// Tətbiq dayanarkən gözləmə kəsilə bilər, onda yeni cəhd başlamır
	private static boolean pauseBeforeRetry() {
		try {
			Thread.sleep(RETRY_DELAY);
			return true;
		}
		catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
			return false;
		}
	}

	// Yalnız commit-dən sonra çağırılır ki, geri qaytarılan nəticə loga düşməsin
	private static void logResult(WebhookLog webhookLog) {
		switch (webhookLog.getStatus()) {
			case PROCESSED -> log.info("Webhook {} processed: order {}", webhookLog.getId(), webhookLog.getOrderId());
			case IGNORED -> log.info("Webhook {} ignored: {}", webhookLog.getId(), webhookLog.getReason());
			default -> log.warn("Webhook {} failed: {}", webhookLog.getId(), webhookLog.getReason());
		}
	}

	// Bu çağırışda emal olunan webhook-u qaytarır, əvvəldən nəticəsi varsa boş qaytarır
	private Optional<WebhookLog> updateOrder(WebhookLog webhookLog) {
		// Event təkrar gələ bilər, artıq nəticəsi olan webhook ikinci dəfə emal edilmir
		if (webhookLog.getStatus() != WebhookStatus.RECEIVED) {
			return Optional.empty();
		}
		OrderStatus next = toOrderStatus(webhookLog.getProvider(), webhookLog.getEventType());
		if (next == null) {
			webhookLog.complete(WebhookStatus.IGNORED, "Unknown event type");
			return Optional.of(webhookLog);
		}
		switch (orderStatusUpdater.updateStatus(webhookLog.getOrderId(), next)) {
			case UPDATED -> webhookLog.complete(WebhookStatus.PROCESSED, null);
			case TRANSITION_NOT_ALLOWED -> webhookLog.complete(WebhookStatus.IGNORED,
					"The current order status cannot change to " + next);
			case ORDER_NOT_FOUND -> webhookLog.complete(WebhookStatus.FAILED, "Order not found");
		}
		return Optional.of(webhookLog);
	}

	private void fail(Long logId, String reason) {
		transaction.executeWithoutResult(status -> find(logId).complete(WebhookStatus.FAILED, reason));
	}

	private WebhookLog find(Long logId) {
		return logRepository.findById(logId).orElseThrow();
	}

	// Hər provayder yalnız öz hadisələrini göndərə bilər: çatdırılma sistemi sifarişi ödənilmiş edə bilməz
	private static OrderStatus toOrderStatus(WebhookProvider provider, String eventType) {
		return switch (provider) {
			case PAYMENT -> switch (eventType) {
				case "payment.succeeded" -> OrderStatus.PAID;
				case "payment.failed" -> OrderStatus.PAYMENT_FAILED;
				default -> null;
			};
			case SHIPMENT -> switch (eventType) {
				case "shipment.shipped" -> OrderStatus.SHIPPED;
				case "shipment.delivered" -> OrderStatus.DELIVERED;
				default -> null;
			};
		};
	}

}
