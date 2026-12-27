package com.devlab.ordertracker.order.domain;

import java.time.Instant;

import com.devlab.ordertracker.order.OrderStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "order_status_history")
public class OrderStatusHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "order_id", nullable = false, updatable = false)
	private Order order;

	@Enumerated(EnumType.STRING)
	@Column(length = 20, updatable = false)
	private OrderStatus fromStatus;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20, updatable = false)
	private OrderStatus toStatus;

	@CreationTimestamp
	@Column(nullable = false, updatable = false)
	private Instant changedAt;

	protected OrderStatusHistory() {
	}

	OrderStatusHistory(Order order, OrderStatus fromStatus, OrderStatus toStatus) {
		this.order = order;
		this.fromStatus = fromStatus;
		this.toStatus = toStatus;
	}

	public Long getId() {
		return id;
	}

	public OrderStatus getFromStatus() {
		return fromStatus;
	}

	public OrderStatus getToStatus() {
		return toStatus;
	}

	public Instant getChangedAt() {
		return changedAt;
	}

}
