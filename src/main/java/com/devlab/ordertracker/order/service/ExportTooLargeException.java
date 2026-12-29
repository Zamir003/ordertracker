package com.devlab.ordertracker.order.service;

import com.devlab.ordertracker.common.ApiException;
import org.springframework.http.HttpStatus;

class ExportTooLargeException extends ApiException {

	ExportTooLargeException(int maxRows) {
		super(HttpStatus.BAD_REQUEST, "EXPORT_TOO_LARGE",
				"The export has more than " + maxRows + " rows, please choose a shorter period");
	}

}
