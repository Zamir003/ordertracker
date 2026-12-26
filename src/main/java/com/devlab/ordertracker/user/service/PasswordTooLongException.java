package com.devlab.ordertracker.user.service;

import com.devlab.ordertracker.common.ApiException;
import org.springframework.http.HttpStatus;

class PasswordTooLongException extends ApiException {

	PasswordTooLongException() {
		super(HttpStatus.BAD_REQUEST, "PASSWORD_TOO_LONG", "Password must not exceed 72 bytes");
	}

}
