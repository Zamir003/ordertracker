package com.devlab.ordertracker.user.security;

import com.devlab.ordertracker.common.ApiException;
import org.springframework.http.HttpStatus;

class ForbiddenException extends ApiException {

	ForbiddenException() {
		super(HttpStatus.FORBIDDEN, "FORBIDDEN", "You do not have permission to access this resource");
	}

}
