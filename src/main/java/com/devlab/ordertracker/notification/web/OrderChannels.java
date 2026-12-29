package com.devlab.ordertracker.notification.web;

/**
 * Status yeniliklərinin göndərildiyi WebSocket kanalları.
 */
final class OrderChannels {

	/** Hər istifadəçinin öz sifarişləri. Spring bunu istifadəçinin şəxsi kanalına çevirir. */
	static final String OWN_ORDERS_SUBSCRIPTION = "/user/queue/orders";

	/** Bütün sifarişlər, yalnız admin üçün. */
	static final String ALL_ORDERS = "/topic/orders";

	private OrderChannels() {
	}

}
