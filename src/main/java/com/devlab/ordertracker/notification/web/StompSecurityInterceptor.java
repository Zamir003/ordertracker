package com.devlab.ordertracker.notification.web;

import com.devlab.ordertracker.user.AccessTokenVerifier;
import org.springframework.http.HttpHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

/**
 * Müştəridən gələn hər STOMP mesajını yoxlayır. Atılan xəta müştəriyə ERROR kimi gedir və bağlantı bağlanır.
 */
@Component
class StompSecurityInterceptor implements ChannelInterceptor {

	private static final String BEARER_PREFIX = "Bearer ";

	private final AccessTokenVerifier tokenVerifier;
	private final WebSocketSessionExpiry sessionExpiry;

	StompSecurityInterceptor(AccessTokenVerifier tokenVerifier, WebSocketSessionExpiry sessionExpiry) {
		this.tokenVerifier = tokenVerifier;
		this.sessionExpiry = sessionExpiry;
	}

	@Override
	public Message<?> preSend(Message<?> message, MessageChannel channel) {
		StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
		if (accessor == null) {
			throw new MessageDeliveryException("Unsupported message");
		}
		StompCommand command = accessor.getCommand();
		// Əmri olmayan mesaj heartbeat-dir, bağlantının açıq olduğunu göstərir
		if (command == null) {
			return message;
		}
		switch (command) {
			case CONNECT -> connect(accessor);
			case SUBSCRIBE -> checkSubscription(accessor);
			case UNSUBSCRIBE, DISCONNECT -> {
			}
			// Müştəri mesaj göndərə bilməz, yoxsa başqalarına saxta status yeniliyi yaya bilərdi
			default -> throw new MessageDeliveryException("The " + command + " command is not allowed");
		}
		return message;
	}

	// Bir bağlantı bir token-ə aiddir: ikinci CONNECT sahibini dəyişər, əvvəlki sahibin abunəlikləri isə qalardı
	private void connect(StompHeaderAccessor accessor) {
		if (accessor.getUser() instanceof WebSocketUser) {
			throw new MessageDeliveryException("The session is already connected");
		}
		WebSocketUser user = authenticate(accessor);
		accessor.setUser(user);
		sessionExpiry.closeAt(accessor.getSessionId(), user.expiresAt());
	}

	private WebSocketUser authenticate(StompHeaderAccessor accessor) {
		String header = accessor.getFirstNativeHeader(HttpHeaders.AUTHORIZATION);
		if (header == null || !header.startsWith(BEARER_PREFIX)) {
			throw new MessageDeliveryException("A valid access token is required");
		}
		return tokenVerifier.verifyAccessToken(header.substring(BEARER_PREFIX.length()))
				.map(WebSocketUser::from)
				.orElseThrow(() -> new MessageDeliveryException("A valid access token is required"));
	}

	// Yalnız siyahıdakı kanallara icazə var
	private static void checkSubscription(StompHeaderAccessor accessor) {
		if (!(accessor.getUser() instanceof WebSocketUser user)) {
			throw new MessageDeliveryException("A valid access token is required");
		}
		String destination = accessor.getDestination();
		boolean allowed = OrderChannels.OWN_ORDERS_SUBSCRIPTION.equals(destination)
				|| (user.admin() && OrderChannels.ALL_ORDERS.equals(destination));
		if (!allowed) {
			throw new MessageDeliveryException("You do not have permission to subscribe to this destination");
		}
	}

}
