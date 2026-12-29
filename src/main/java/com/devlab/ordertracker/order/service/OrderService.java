package com.devlab.ordertracker.order.service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import com.devlab.ordertracker.order.OrderStatus;
import com.devlab.ordertracker.order.OrderStatusChanged;
import com.devlab.ordertracker.order.OrderStatusUpdateResult;
import com.devlab.ordertracker.order.OrderStatusUpdater;
import com.devlab.ordertracker.order.domain.Order;
import com.devlab.ordertracker.order.domain.OrderRepository;
import com.devlab.ordertracker.order.domain.OrderStatusHistory;
import com.devlab.ordertracker.order.domain.OrderStatusHistoryRepository;
import com.devlab.ordertracker.order.web.OrderRequest;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class OrderService implements OrderStatusUpdater {

	private static final Logger log = LoggerFactory.getLogger(OrderService.class);
	private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "createdAt", "id");

	private final OrderRepository orderRepository;
	private final OrderStatusHistoryRepository historyRepository;
	private final EntityManager entityManager;
	private final ApplicationEventPublisher eventPublisher;

	OrderService(OrderRepository orderRepository, OrderStatusHistoryRepository historyRepository,
			EntityManager entityManager, ApplicationEventPublisher eventPublisher) {
		this.orderRepository = orderRepository;
		this.historyRepository = historyRepository;
		this.entityManager = entityManager;
		this.eventPublisher = eventPublisher;
	}

	@Transactional
	public Order create(OrderRequest request, CurrentUser user) {
		Order order = new Order(user.id());
		addItems(order, request);
		Order saved = orderRepository.save(order);
		logAfterCommit("Order {} created by user {}", saved.getId(), user.id());
		return saved;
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

	// Əvvəl sifarişin özü yoxlanır ki, başqasının tarixçəsinə baxmaq olmasın
	@Transactional(readOnly = true)
	public List<OrderStatusHistory> getHistory(Long id, CurrentUser user) {
		Order order = requireVisible(orderRepository.findById(id), user);
		return historyRepository.findByOrderIdOrderById(order.getId());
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
		logAfterCommit("Order {} edited by user {}", order.getId(), user.id());
		return order;
	}

	@Transactional
	public void cancel(Long id, CurrentUser user) {
		Order order = requireVisible(orderRepository.findById(id), user);
		if (!order.getStatus().canTransitionTo(OrderStatus.CANCELLED)) {
			throw new OrderNotCancellableException();
		}
		changeStatus(order, OrderStatus.CANCELLED);
	}

	@Override
	@Transactional
	public OrderStatusUpdateResult updateStatus(Long orderId, OrderStatus next) {
		Optional<Order> found = orderRepository.findById(orderId);
		if (found.isEmpty()) {
			return OrderStatusUpdateResult.ORDER_NOT_FOUND;
		}
		Order order = found.get();
		if (!order.getStatus().canTransitionTo(next)) {
			return OrderStatusUpdateResult.TRANSITION_NOT_ALLOWED;
		}
		changeStatus(order, next);
		return OrderStatusUpdateResult.UPDATED;
	}

	private void changeStatus(Order order, OrderStatus next) {
		OrderStatus previous = order.getStatus();
		order.changeStatus(next);
		eventPublisher.publishEvent(
				new OrderStatusChanged(order.getId(), order.getUserId(), previous, next, Instant.now()));
		logAfterCommit("Order {} status changed from {} to {}", order.getId(), previous, next);
	}

	// Commit alınmasa dəyişiklik geri qayıdır, ona görə log yalnız uğurlu commit-dən sonra yazılır
	private static void logAfterCommit(String message, Object... arguments) {
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {

			@Override
			public void afterCommit() {
				log.info(message, arguments);
			}

		});
	}

	private static Order requireVisible(Optional<Order> order, CurrentUser user) {
		return order.filter(found -> user.admin() || found.getUserId().equals(user.id()))
				.orElseThrow(OrderNotFoundException::new);
	}

	private static void addItems(Order order, OrderRequest request) {
		request.items().forEach(item -> order.addItem(item.productName(), item.unitPrice(), item.quantity()));
	}

}
