package com.devlab.ordertracker.order;

import java.time.Instant;

/**
 * Sifarişin statusu dəyişəndə yayılan event. Sifariş yarananda yayılmır.
 * Tranzaksiya bitməmiş yayılır, ona görə dinləyən modul onu yalnız commit-dən sonra emal etməlidir.
 */
public record OrderStatusChanged(Long orderId, Long userId, OrderStatus fromStatus, OrderStatus toStatus,
		Instant changedAt) {
}
