package com.devlab.ordertracker.notification.web;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.WebSocketHandlerDecorator;
import org.springframework.web.socket.handler.WebSocketHandlerDecoratorFactory;

/**
 * Token-in vaxtı bitəndə WebSocket bağlantısını bağlayır: token yalnız qoşulanda yoxlanır, bağlantı isə saatlarla açıq qala bilər.
 */
@Component
class WebSocketSessionExpiry implements WebSocketHandlerDecoratorFactory {

	private static final Logger log = LoggerFactory.getLogger(WebSocketSessionExpiry.class);
	private static final CloseStatus TOKEN_EXPIRED =
			CloseStatus.POLICY_VIOLATION.withReason("The access token has expired");

	private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
	private final Map<String, ScheduledFuture<?>> timers = new ConcurrentHashMap<>();
	private final TaskScheduler scheduler;

	// @Lazy: scheduler-i yaradan WebSocket ayarları özü bu sinifdən asılıdır
	WebSocketSessionExpiry(@Lazy @Qualifier("messageBrokerTaskScheduler") TaskScheduler scheduler) {
		this.scheduler = scheduler;
	}

	@Override
	public WebSocketHandler decorate(WebSocketHandler handler) {
		return new WebSocketHandlerDecorator(handler) {

			@Override
			public void afterConnectionEstablished(WebSocketSession session) throws Exception {
				sessions.put(session.getId(), session);
				super.afterConnectionEstablished(session);
			}

			@Override
			public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
				sessions.remove(session.getId());
				ScheduledFuture<?> timer = timers.remove(session.getId());
				if (timer != null) {
					timer.cancel(false);
				}
				super.afterConnectionClosed(session, status);
			}

		};
	}

	void closeAt(String sessionId, Instant expiresAt) {
		WebSocketSession session = sessions.get(sessionId);
		if (session != null) {
			timers.put(sessionId, scheduler.schedule(() -> close(session), expiresAt));
		}
	}

	private static void close(WebSocketSession session) {
		try {
			session.close(TOKEN_EXPIRED);
		}
		catch (IOException ex) {
			log.warn("WebSocket session {} was not closed cleanly", session.getId(), ex);
		}
	}

}
