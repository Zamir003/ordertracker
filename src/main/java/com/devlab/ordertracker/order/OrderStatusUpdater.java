package com.devlab.ordertracker.order;

/**
 * Digər modulların sifarişin statusunu dəyişməsi üçün açıq API. İstifadəçi yoxlanmır, sorğunu çağıran modul təsdiqləyir.
 */
public interface OrderStatusUpdater {

	OrderStatusUpdateResult updateStatus(Long orderId, OrderStatus next);

}
