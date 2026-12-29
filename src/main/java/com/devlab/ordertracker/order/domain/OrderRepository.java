package com.devlab.ordertracker.order.domain;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrderRepository extends JpaRepository<Order, Long> {

	Page<Order> findByUserId(Long userId, Pageable pageable);

	@EntityGraph(attributePaths = "items")
	Optional<Order> findWithItemsById(Long id);

	@Query("""
			select new com.devlab.ordertracker.order.domain.OrderStatusTotal(o.status, count(o), sum(o.totalAmount))
			from Order o
			where o.createdAt >= :since
			group by o.status""")
	List<OrderStatusTotal> sumByStatusSince(Instant since);

	@Query("""
			select new com.devlab.ordertracker.order.domain.OrderExportRow(o.id, o.userId, o.status, o.createdAt,
				i.productName, i.unitPrice, i.quantity)
			from OrderItem i
			join i.order o
			where o.createdAt >= :createdFrom and o.createdAt < :createdBefore
				and (:allUsers = true or o.userId = :userId)
			order by o.id desc, i.id""")
	List<OrderExportRow> findExportRows(Instant createdFrom, Instant createdBefore, boolean allUsers, Long userId,
			Limit limit);

}
