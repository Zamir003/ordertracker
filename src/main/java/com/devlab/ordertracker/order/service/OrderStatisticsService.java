package com.devlab.ordertracker.order.service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

import com.devlab.ordertracker.order.OrderStatus;
import com.devlab.ordertracker.order.domain.OrderRepository;
import com.devlab.ordertracker.order.domain.OrderStatusTotal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderStatisticsService {

	// Yalnız pulu alınmış sifarişlər gəlir sayılır
	private static final Set<OrderStatus> PAID_STATUSES = Set.of(OrderStatus.PAID, OrderStatus.SHIPPED,
			OrderStatus.DELIVERED);

	private final OrderRepository orderRepository;

	OrderStatisticsService(OrderRepository orderRepository) {
		this.orderRepository = orderRepository;
	}

	@Transactional(readOnly = true)
	public OrderStatistics summarize(int days) {
		Instant since = Instant.now().minus(Duration.ofDays(days));
		// Baza yalnız mövcud statusları qaytarır, qalanları cavabda 0 kimi görünsün deyə əvvəlcədən yazılır
		Map<OrderStatus, Long> counts = new EnumMap<>(OrderStatus.class);
		for (OrderStatus status : OrderStatus.values()) {
			counts.put(status, 0L);
		}
		long total = 0;
		BigDecimal revenue = BigDecimal.ZERO.setScale(2);
		for (OrderStatusTotal row : orderRepository.sumByStatusSince(since)) {
			counts.put(row.status(), row.count());
			total += row.count();
			if (PAID_STATUSES.contains(row.status())) {
				revenue = revenue.add(row.amount());
			}
		}
		return new OrderStatistics(since, total, counts, revenue);
	}

}
