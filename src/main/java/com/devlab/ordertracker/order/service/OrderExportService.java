package com.devlab.ordertracker.order.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import com.devlab.ordertracker.order.domain.OrderExportRow;
import com.devlab.ordertracker.order.domain.OrderRepository;
import com.devlab.ordertracker.order.domain.OrderStatusHistoryExportRow;
import com.devlab.ordertracker.order.domain.OrderStatusHistoryRepository;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class OrderExportService {

	private static final int MAX_ROWS = 10_000;
	private static final int DEFAULT_DAYS = 30;
	// Bir sətir artıq istənilir ki, limitin keçildiyi bilinsin və fayl səssizcə yarımçıq qalmasın
	private static final Limit QUERY_LIMIT = Limit.of(MAX_ROWS + 1);

	private final OrderRepository orderRepository;
	private final OrderStatusHistoryRepository historyRepository;

	OrderExportService(OrderRepository orderRepository, OrderStatusHistoryRepository historyRepository) {
		this.orderRepository = orderRepository;
		this.historyRepository = historyRepository;
	}

	public List<OrderExportRow> exportOrders(LocalDate from, LocalDate to, CurrentUser user) {
		Period period = Period.of(from, to);
		return requireWithinLimit(orderRepository.findExportRows(period.start(), period.end(), user.admin(),
				user.id(), QUERY_LIMIT));
	}

	public List<OrderStatusHistoryExportRow> exportHistory(LocalDate from, LocalDate to, CurrentUser user) {
		Period period = Period.of(from, to);
		return requireWithinLimit(historyRepository.findExportRows(period.start(), period.end(), user.admin(),
				user.id(), QUERY_LIMIT));
	}

	private static <T> List<T> requireWithinLimit(List<T> rows) {
		if (rows.size() > MAX_ROWS) {
			throw new ExportTooLargeException(MAX_ROWS);
		}
		return rows;
	}

	// Günlər UTC ilə hesablanır, hər iki tarix daxildir. end növbəti günün başlanğıcıdır və özü daxil deyil
	private record Period(Instant start, Instant end) {

		static Period of(LocalDate from, LocalDate to) {
			LocalDate last = to != null ? to : LocalDate.now(ZoneOffset.UTC);
			LocalDate first = from != null ? from : last.minusDays(DEFAULT_DAYS - 1);
			if (first.isAfter(last)) {
				throw new InvalidDateRangeException();
			}
			return new Period(startOfDay(first), startOfDay(last.plusDays(1)));
		}

		private static Instant startOfDay(LocalDate date) {
			return date.atStartOfDay(ZoneOffset.UTC).toInstant();
		}

	}

}
