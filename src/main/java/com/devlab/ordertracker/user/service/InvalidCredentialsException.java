package com.devlab.ordertracker.user.service;

import com.devlab.ordertracker.common.ApiException;
import org.springframework.http.HttpStatus;

class InvalidCredentialsException extends ApiException {

	InvalidCredentialsException() {
		super(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Invalid email or password");
	}

}
