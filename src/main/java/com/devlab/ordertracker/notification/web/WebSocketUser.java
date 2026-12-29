package com.devlab.ordertracker.notification.web;

import java.security.Principal;

import com.devlab.ordertracker.user.AuthenticatedUser;

/**
 * WebSocket bağlantısının sahibi. Spring şəxsi kanalı adına görə tapır, ad isə istifadəçinin ID-sidir.
 */
record WebSocketUser(Long id, boolean admin) implements Principal {

	static WebSocketUser from(AuthenticatedUser user) {
		return new WebSocketUser(user.id(), user.admin());
	}

	@Override
	public String getName() {
		return id.toString();
	}

}
