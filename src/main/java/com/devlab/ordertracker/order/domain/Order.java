package com.devlab.ordertracker.order.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.devlab.ordertracker.order.OrderStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "orders")
public class Order {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, updatable = false)
	private Long userId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private OrderStatus status;

	@Column(nullable = false, precision = 19, scale = 2)
	private BigDecimal totalAmount = BigDecimal.ZERO;

	@OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("id")
	private List<OrderItem> items = new ArrayList<>();

	@OneToMany(mappedBy = "order", cascade = CascadeType.PERSIST)
	private List<OrderStatusHistory> statusHistory = new ArrayList<>();

	@CreationTimestamp
	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	@Version
	@Column(nullable = false)
	private Long version;

	protected Order() {
	}

	public Order(Long userId) {
		this.userId = userId;
		this.status = OrderStatus.PENDING_PAYMENT;
		statusHistory.add(new OrderStatusHistory(this, null, status));
	}

	// Məhsullar yalnız bu metodla əlavə olunur ki, ümumi məbləğ həmişə düzgün qalsın
	public void addItem(String productName, BigDecimal unitPrice, int quantity) {
		OrderItem item = new OrderItem(this, productName, unitPrice, quantity);
		items.add(item);
		totalAmount = totalAmount.add(item.getLineTotal());
	}

	public void clearItems() {
		items.clear();
		totalAmount = BigDecimal.ZERO;
	}

	public boolean isEditable() {
		return status == OrderStatus.PENDING_PAYMENT;
	}

	// Status yalnız bu metodla dəyişir ki, hər dəyişiklik yoxlansın və tarixçəyə düşsün
	public void changeStatus(OrderStatus next) {
		if (!status.canTransitionTo(next)) {
			throw new IllegalStateException("Order status cannot change from " + status + " to " + next);
		}
		statusHistory.add(new OrderStatusHistory(this, status, next));
		status = next;
	}

	public Long getId() {
		return id;
	}

	public Long getUserId() {
		return userId;
	}

	public OrderStatus getStatus() {
		return status;
	}

	public BigDecimal getTotalAmount() {
		return totalAmount;
	}

	public List<OrderItem> getItems() {
		return Collections.unmodifiableList(items);
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

}
