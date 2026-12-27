package com.devlab.ordertracker.common;

import java.net.URI;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	private static final String CODE = "code";
	private static final String ERRORS = "errors";
	private static final String VALIDATION_FAILED = "VALIDATION_FAILED";

	@ExceptionHandler
	ResponseEntity<Object> handleApiException(ApiException ex, WebRequest request) {
		ProblemDetail body = ProblemDetail.forStatusAndDetail(ex.getStatus(), ex.getMessage());
		body.setProperty(CODE, ex.getCode());
		return handleExceptionInternal(ex, body, new HttpHeaders(), ex.getStatus(), request);
	}

	// Eyni məlumatı eyni anda iki əməliyyat dəyişəndə (@Version) ikincisi bu xətanı alır
	@ExceptionHandler
	ResponseEntity<Object> handleConcurrentModification(OptimisticLockingFailureException ex, WebRequest request) {
		HttpStatus status = HttpStatus.CONFLICT;
		ProblemDetail body = ProblemDetail.forStatusAndDetail(status,
				"The resource was changed by another operation, please try again");
		body.setProperty(CODE, "CONCURRENT_MODIFICATION");
		return handleExceptionInternal(ex, body, new HttpHeaders(), status, request);
	}

	@ExceptionHandler
	ResponseEntity<Object> handleUnexpectedException(Exception ex, WebRequest request) {
		log.error("Unexpected error", ex);
		HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
		ProblemDetail body = ProblemDetail.forStatusAndDetail(status, "An unexpected error occurred");
		return handleExceptionInternal(ex, body, new HttpHeaders(), status, request);
	}

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		List<FieldViolation> errors = ex.getAllErrors().stream()
				.map(error -> toViolation(error, error.getObjectName()))
				.toList();
		return handleExceptionInternal(ex, validationProblem(status, errors), headers, status, request);
	}

	@Override
	protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		if (status.is5xxServerError()) {
			return handleUnexpectedException(ex, request);
		}
		List<FieldViolation> errors = ex.getParameterValidationResults().stream()
				.flatMap(result -> result.getResolvableErrors().stream()
						.map(error -> toViolation(error, result.getMethodParameter().getParameterName())))
				.toList();
		return handleExceptionInternal(ex, validationProblem(status, errors), headers, status, request);
	}

	// Bütün xətalara sorğunun ünvanını, Spring-in standart xətalarına isə "code" da əlavə edir, məsələn: NOT_FOUND
	@Override
	protected ResponseEntity<Object> createResponseEntity(Object body, HttpHeaders headers,
			HttpStatusCode statusCode, WebRequest request) {
		if (body instanceof ProblemDetail problem) {
			if (problem.getProperties() == null || !problem.getProperties().containsKey(CODE)) {
				HttpStatus status = HttpStatus.resolve(statusCode.value());
				problem.setProperty(CODE, status != null ? status.name() : "HTTP_" + statusCode.value());
			}
			if (problem.getInstance() == null && request instanceof ServletWebRequest servletRequest) {
				problem.setInstance(URI.create(servletRequest.getRequest().getRequestURI()));
			}
		}
		return super.createResponseEntity(body, headers, statusCode, request);
	}

	private static ProblemDetail validationProblem(HttpStatusCode status, List<FieldViolation> errors) {
		ProblemDetail body = ProblemDetail.forStatusAndDetail(status, "Validation failed");
		body.setProperty(CODE, VALIDATION_FAILED);
		body.setProperty(ERRORS, errors);
		return body;
	}

	private static FieldViolation toViolation(MessageSourceResolvable error, String fallbackName) {
		String field = error instanceof FieldError fieldError ? fieldError.getField() : fallbackName;
		return new FieldViolation(field, error.getDefaultMessage());
	}

}
