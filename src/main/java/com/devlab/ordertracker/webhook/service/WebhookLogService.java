package com.devlab.ordertracker.webhook.service;

import com.devlab.ordertracker.webhook.domain.WebhookLog;
import com.devlab.ordertracker.webhook.domain.WebhookLogRepository;
import com.devlab.ordertracker.webhook.domain.WebhookStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

	public Page<WebhookLog> list(WebhookStatus status, int page, int size) {
		Pageable pageable = PageRequest.of(page, size, NEWEST_FIRST);
		return status == null ? logRepository.findAll(pageable) : logRepository.findByStatus(status, pageable);
	}

	public WebhookLog get(Long id) {
		return logRepository.findById(id).orElseThrow(WebhookLogNotFoundException::new);
	}

}
