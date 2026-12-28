package com.devlab.ordertracker.notification.service;

import java.util.Optional;

import com.devlab.ordertracker.order.OrderStatus;

record OrderEmail(String subject, String text) {

	// Yeni status əlavə olunsa, switch kompilyasiya olunmayacaq və onun mətni unudulmayacaq
	static Optional<OrderEmail> forStatus(OrderStatus status, Long orderId) {
		return switch (status) {
			// Sifariş bu statusla yaranır, event göndərilmir
			case PENDING_PAYMENT -> Optional.empty();
			case PAID -> create("Payment received for order #%d", """
					We have received your payment for order #%d.
					We will let you know when it is shipped.""", orderId);
			case PAYMENT_FAILED -> create("Payment failed for order #%d", """
					The payment for order #%d was not successful.
					Please try to pay again.""", orderId);
			case SHIPPED -> create("Order #%d has been shipped", """
					Your order #%d is on its way.
					We will let you know when it is delivered.""", orderId);
			case DELIVERED -> create("Order #%d has been delivered", """
					Your order #%d has been delivered.
					Thank you for shopping with us.""", orderId);
			case CANCELLED -> create("Order #%d has been cancelled", """
					Your order #%d has been cancelled.""", orderId);
		};
	}

	private static Optional<OrderEmail> create(String subject, String body, Long orderId) {
		String text = "Hello,\n\n" + body.formatted(orderId) + "\n\nOrderTracker\n";
		return Optional.of(new OrderEmail(subject.formatted(orderId), text));
	}

}
