package com.devlab.ordertracker.user.security;

import com.devlab.ordertracker.common.ApiException;
import org.springframework.http.HttpStatus;

class UnauthorizedException extends ApiException {

	UnauthorizedException() {
		super(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "A valid access token is required");
	}

}
