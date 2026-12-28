package com.devlab.ordertracker.webhook.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import com.devlab.ordertracker.webhook.domain.WebhookLog;
import com.devlab.ordertracker.webhook.domain.WebhookLogRepository;
import com.devlab.ordertracker.webhook.domain.WebhookStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class WebhookLogService {

	private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "receivedAt", "id");

	private final WebhookLogRepository logRepository;

	WebhookLogService(WebhookLogRepository logRepository) {
		this.logRepository = logRepository;
	}

	// Verilməyən (null) filtr nəzərə alınmır. Günlər UTC ilə hesablanır, hər iki tarix daxildir
	public Page<WebhookLog> list(WebhookStatus status, LocalDate from, LocalDate to, int page, int size) {
		if (from != null && to != null && from.isAfter(to)) {
			throw new InvalidDateRangeException();
		}
		Specification<WebhookLog> filter = Specification.unrestricted();
		if (status != null) {
			filter = filter.and((log, query, builder) -> builder.equal(log.get("status"), status));
		}
		if (from != null) {
			Instant start = startOfDay(from);
			filter = filter.and((log, query, builder) -> builder.greaterThanOrEqualTo(log.get("receivedAt"), start));
		}
		if (to != null) {
			// Son günün özü də düşsün deyə növbəti günün başlanğıcından əvvəlkilər götürülür
			Instant end = startOfDay(to.plusDays(1));
			filter = filter.and((log, query, builder) -> builder.lessThan(log.get("receivedAt"), end));
		}
		Pageable pageable = PageRequest.of(page, size, NEWEST_FIRST);
		return logRepository.findAll(filter, pageable);
	}

	public WebhookLog get(Long id) {
		return logRepository.findById(id).orElseThrow(WebhookLogNotFoundException::new);
	}

	private static Instant startOfDay(LocalDate date) {
		return date.atStartOfDay(ZoneOffset.UTC).toInstant();
	}

}
