package com.devlab.ordertracker.notification.web;

/**
 * Status yeniliklərinin göndərildiyi WebSocket kanalları.
 */
final class OrderChannels {

	/** Hər istifadəçinin öz sifarişləri. Göndərəndə kimə getdiyi ayrıca göstərilir. */
	static final String OWN_ORDERS = "/queue/orders";

	/** Müştəri həmin kanala bu adla abunə olur. Spring onu istifadəçinin şəxsi kanalına çevirir. */
	static final String OWN_ORDERS_SUBSCRIPTION = "/user" + OWN_ORDERS;

	/** Bütün sifarişlər, yalnız admin üçün. */
	static final String ALL_ORDERS = "/topic/orders";

	private OrderChannels() {
	}

}
