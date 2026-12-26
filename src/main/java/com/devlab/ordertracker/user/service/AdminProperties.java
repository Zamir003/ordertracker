package com.devlab.ordertracker.user.service;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.StringUtils;

@ConfigurationProperties("app.admin")
record AdminProperties(String email, String password) {

	boolean isComplete() {
		return StringUtils.hasText(email) && StringUtils.hasText(password);
	}

}
