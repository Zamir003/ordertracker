package com.devlab.ordertracker.order;

/**
 * Sifarişin statusu. Webhook və bildiriş modulları da istifadə edəcək, ona görə modulun açıq API-sindədir.
 */
public enum OrderStatus {
	PENDING_PAYMENT, PAYMENT_FAILED, PAID, SHIPPED, DELIVERED, CANCELLED
}
