package com.devlab.ordertracker.notification.web;

import com.devlab.ordertracker.order.OrderStatusChanged;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
class OrderStatusPushListener {

	private static final Logger log = LoggerFactory.getLogger(OrderStatusPushListener.class);

	private final SimpMessagingTemplate messagingTemplate;

	OrderStatusPushListener(SimpMessagingTemplate messagingTemplate) {
		this.messagingTemplate = messagingTemplate;
	}

	// Xəta burada tutulur: tutulmasa, event email-lərlə birlikdə təkrar göndərilər və köhnə status canlı yenilik kimi gələrdi
	@Async
	@TransactionalEventListener
	public void onStatusChanged(OrderStatusChanged event) {
		OrderStatusMessage message = OrderStatusMessage.from(event);
		try {
			messagingTemplate.convertAndSendToUser(event.userId().toString(), OrderChannels.OWN_ORDERS, message);
			messagingTemplate.convertAndSend(OrderChannels.ALL_ORDERS, message);
		}
		catch (RuntimeException ex) {
			log.warn("The status update of order {} was not pushed", event.orderId(), ex);
		}
	}

}
