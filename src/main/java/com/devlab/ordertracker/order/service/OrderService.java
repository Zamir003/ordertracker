package com.devlab.ordertracker.order.service;

import java.util.Optional;

import com.devlab.ordertracker.order.domain.Order;
import com.devlab.ordertracker.order.domain.OrderRepository;
import com.devlab.ordertracker.order.web.OrderRequest;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

	private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "createdAt", "id");

	private final OrderRepository orderRepository;
	private final EntityManager entityManager;

	OrderService(OrderRepository orderRepository, EntityManager entityManager) {
		this.orderRepository = orderRepository;
		this.entityManager = entityManager;
	}

	@Transactional
	public Order create(OrderRequest request, CurrentUser user) {
		Order order = new Order(user.id());
		addItems(order, request);
		return orderRepository.save(order);
	}

	@Transactional(readOnly = true)
	public Page<Order> list(int page, int size, CurrentUser user) {
		Pageable pageable = PageRequest.of(page, size, NEWEST_FIRST);
		return user.admin() ? orderRepository.findAll(pageable) : orderRepository.findByUserId(user.id(), pageable);
	}

	@Transactional(readOnly = true)
	public Order get(Long id, CurrentUser user) {
		return requireVisible(orderRepository.findWithItemsById(id), user);
	}

	@Transactional
	public Order update(Long id, OrderRequest request, CurrentUser user) {
		Order order = requireVisible(orderRepository.findWithItemsById(id), user);
		if (!order.getUserId().equals(user.id())) {
			throw new OrderEditForbiddenException();
		}
		if (!order.isEditable()) {
			throw new OrderNotEditableException();
		}
		// Məbləğ dəyişməsə də versiya artır, yoxsa eyni anda ödənilən sifarişin məhsulları dəyişə bilərdi
		entityManager.lock(order, LockModeType.OPTIMISTIC_FORCE_INCREMENT);
		order.clearItems();
		addItems(order, request);
		return order;
	}

	@Transactional
	public void cancel(Long id, CurrentUser user) {
		Order order = requireVisible(orderRepository.findById(id), user);
		if (!order.isCancellable()) {
			throw new OrderNotCancellableException();
		}
		order.cancel();
	}

	private static Order requireVisible(Optional<Order> order, CurrentUser user) {
		return order.filter(found -> user.admin() || found.getUserId().equals(user.id()))
				.orElseThrow(OrderNotFoundException::new);
	}

	private static void addItems(Order order, OrderRequest request) {
		request.items().forEach(item -> order.addItem(item.productName(), item.unitPrice(), item.quantity()));
	}

}
