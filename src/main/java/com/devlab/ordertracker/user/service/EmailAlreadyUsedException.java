package com.devlab.ordertracker.user.service;

import com.devlab.ordertracker.common.ApiException;
import org.springframework.http.HttpStatus;

class EmailAlreadyUsedException extends ApiException {

	EmailAlreadyUsedException() {
		super(HttpStatus.CONFLICT, "EMAIL_ALREADY_USED", "Email is already registered");
	}

}
