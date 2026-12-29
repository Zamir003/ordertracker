package com.devlab.ordertracker.notification.web;

import java.security.Principal;
import java.time.Instant;

import com.devlab.ordertracker.user.AuthenticatedUser;

/**
 * WebSocket bağlantısının sahibi. Spring şəxsi kanalı adına görə tapır, ad isə istifadəçinin ID-sidir.
 */
record WebSocketUser(Long id, boolean admin, Instant expiresAt) implements Principal {

	static WebSocketUser from(AuthenticatedUser user) {
		return new WebSocketUser(user.id(), user.admin(), user.expiresAt());
	}

	@Override
	public String getName() {
		return id.toString();
	}

}
