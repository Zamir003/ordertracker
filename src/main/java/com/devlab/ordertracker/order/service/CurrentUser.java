package com.devlab.ordertracker.order.service;

import org.springframework.security.core.Authentication;

/**
 * Sorğunu göndərən istifadəçi. Spring Security-dən götürülür ki, sifariş modulu istifadəçi modulundan asılı olmasın.
 */
public record CurrentUser(Long id, boolean admin) {

	public static CurrentUser from(Authentication authentication) {
		boolean admin = authentication.getAuthorities().stream()
				.anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
		return new CurrentUser((Long) authentication.getPrincipal(), admin);
	}

}
