package com.devlab.ordertracker.order.web;

import java.util.List;

import com.devlab.ordertracker.order.service.CurrentUser;
import com.devlab.ordertracker.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Orders")
class OrderController {

	private final OrderService orderService;

	OrderController(OrderService orderService) {
		this.orderService = orderService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Create an order", description = "The total amount is calculated by the server")
	OrderResponse create(@Valid @RequestBody OrderRequest request, Authentication authentication) {
		return OrderResponse.from(orderService.create(request, CurrentUser.from(authentication)));
	}

	@GetMapping
	@Operation(summary = "List orders, newest first",
			description = "A user sees only their own orders, an admin sees all orders. Items are not included")
	PagedModel<OrderSummaryResponse> list(@RequestParam(defaultValue = "0") @Min(0) int page,
			@RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, Authentication authentication) {
		return new PagedModel<>(orderService.list(page, size, CurrentUser.from(authentication))
				.map(OrderSummaryResponse::from));
	}

	@GetMapping("/{id}")
	@Operation(summary = "Get an order with its items",
			description = "Returns 404 if the order does not exist or belongs to another user")
	OrderResponse get(@PathVariable Long id, Authentication authentication) {
		return OrderResponse.from(orderService.get(id, CurrentUser.from(authentication)));
	}

	@GetMapping("/{id}/history")
	@Operation(summary = "Get the status history of an order, oldest first",
			description = "In the first entry fromStatus is null. "
					+ "Returns 404 if the order does not exist or belongs to another user")
	List<OrderStatusHistoryResponse> history(@PathVariable Long id, Authentication authentication) {
		return orderService.getHistory(id, CurrentUser.from(authentication)).stream()
				.map(OrderStatusHistoryResponse::from)
				.toList();
	}

	@PutMapping("/{id}")
	@Operation(summary = "Replace the items of an order",
			description = "Only the owner can edit an order. Returns 409 if the order is not in PENDING_PAYMENT")
	OrderResponse update(@PathVariable Long id, @Valid @RequestBody OrderRequest request,
			Authentication authentication) {
		return OrderResponse.from(orderService.update(id, request, CurrentUser.from(authentication)));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Cancel an order",
			description = "Sets the status to CANCELLED, the order is not deleted. "
					+ "Returns 409 if the order is not in PENDING_PAYMENT or PAYMENT_FAILED")
	void cancel(@PathVariable Long id, Authentication authentication) {
		orderService.cancel(id, CurrentUser.from(authentication));
	}

}
