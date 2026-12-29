package com.devlab.ordertracker.order.domain;

import java.time.Instant;
import java.util.List;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrderStatusHistoryRepository extends JpaRepository<OrderStatusHistory, Long> {

	List<OrderStatusHistory> findByOrderIdOrderById(Long orderId);

	// Tarix filtri sifarişin yaranma tarixinə baxır ki, hər iki export faylı eyni sifarişləri əhatə etsin
	@Query("""
			select new com.devlab.ordertracker.order.domain.OrderStatusHistoryExportRow(o.id, h.fromStatus,
				h.toStatus, h.changedAt)
			from OrderStatusHistory h
			join h.order o
			where o.createdAt >= :createdFrom and o.createdAt < :createdBefore
				and (:allUsers = true or o.userId = :userId)
			order by o.id desc, h.id""")
	List<OrderStatusHistoryExportRow> findExportRows(Instant createdFrom, Instant createdBefore, boolean allUsers,
			Long userId, Limit limit);

}
