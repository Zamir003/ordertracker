package com.devlab.ordertracker.order.web;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import com.devlab.ordertracker.order.domain.OrderExportRow;
import com.devlab.ordertracker.order.domain.OrderStatusHistoryExportRow;
import com.devlab.ordertracker.order.service.CurrentUser;
import com.devlab.ordertracker.order.service.OrderExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders/export")
@Tag(name = "Orders")
class OrderExportController {

	private static final String TEXT_CSV = "text/csv";
	private static final MediaType CSV_UTF_8 = new MediaType("text", "csv", StandardCharsets.UTF_8);

	private final OrderExportService exportService;

	OrderExportController(OrderExportService exportService) {
		this.exportService = exportService;
	}

	@GetMapping(produces = TEXT_CSV)
	@Operation(summary = "Export orders as CSV, one row per item, newest orders first",
			description = "A user exports only their own orders, an admin exports all orders. Filtered by the date "
					+ "created: dates are in UTC, format 2026-12-28, both days are included. Without dates the last "
					+ "30 days are exported. Returns 400 if there are more than 10000 rows")
	ResponseEntity<byte[]> exportOrders(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
			Authentication authentication) {
		CsvWriter csv = new CsvWriter("order_id", "user_id", "status", "created_at", "product_name", "unit_price",
				"quantity", "line_total");
		for (OrderExportRow row : exportService.exportOrders(from, to, CurrentUser.from(authentication))) {
			csv.writeRow(row.orderId(), row.userId(), row.status(), row.createdAt(), row.productName(),
					row.unitPrice(), row.quantity(), row.lineTotal());
		}
		return csvFile("orders.csv", csv);
	}

	@GetMapping(path = "/history", produces = TEXT_CSV)
	@Operation(summary = "Export the status history of orders as CSV, one row per status change",
			description = "Contains the same orders as the order export: the dates filter by the date the order was "
					+ "created, not by the date of the change. In the first row of an order from_status is empty. "
					+ "Without dates the last 30 days are exported. Returns 400 if there are more than 10000 rows")
	ResponseEntity<byte[]> exportHistory(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
			Authentication authentication) {
		CsvWriter csv = new CsvWriter("order_id", "from_status", "to_status", "changed_at");
		for (OrderStatusHistoryExportRow row : exportService.exportHistory(from, to,
				CurrentUser.from(authentication))) {
			csv.writeRow(row.orderId(), row.fromStatus(), row.toStatus(), row.changedAt());
		}
		return csvFile("order-status-history.csv", csv);
	}

	private static ResponseEntity<byte[]> csvFile(String filename, CsvWriter csv) {
		return ResponseEntity.ok()
				.contentType(CSV_UTF_8)
				.header(HttpHeaders.CONTENT_DISPOSITION,
						ContentDisposition.attachment().filename(filename).build().toString())
				.body(csv.toBytes());
	}

}
