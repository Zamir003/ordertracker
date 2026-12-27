package com.devlab.ordertracker.order;

/**
 * Sifarişin statusu. Webhook və bildiriş modulları da istifadə edəcək, ona görə modulun açıq API-sindədir.
 */
public enum OrderStatus {

	PENDING_PAYMENT, PAYMENT_FAILED, PAID, SHIPPED, DELIVERED, CANCELLED;

	public boolean canTransitionTo(OrderStatus next) {
		return switch (this) {
			case PENDING_PAYMENT -> next == PAID || next == PAYMENT_FAILED || next == CANCELLED;
			case PAYMENT_FAILED -> next == PAID || next == CANCELLED;
			case PAID -> next == SHIPPED || next == DELIVERED;
			case SHIPPED -> next == DELIVERED;
			case DELIVERED, CANCELLED -> false;
		};
	}

}
