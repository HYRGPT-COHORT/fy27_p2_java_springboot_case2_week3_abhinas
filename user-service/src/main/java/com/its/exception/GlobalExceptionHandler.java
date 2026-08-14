package com.its.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import io.swagger.v3.oas.annotations.Hidden;

/** Handles application exceptions globally and returns consistent REST error responses. */
@Hidden
@RestControllerAdvice
public class GlobalExceptionHandler {

	/** Handles requests for users that cannot be found. */
	@ExceptionHandler(UserNotFoundException.class)
	public ResponseEntity<Map<String, Object>> handleNotFound(UserNotFoundException ex, WebRequest request) {

		return buildErrorResponse(ex, request, HttpStatus.NOT_FOUND, "User Not Found");
	}

	/** Handles attempts to create users with duplicate email addresses. */
	@ExceptionHandler(DuplicateUserException.class)
	public ResponseEntity<Map<String, Object>> handleDuplicate(DuplicateUserException ex, WebRequest request) {

		return buildErrorResponse(ex, request, HttpStatus.CONFLICT, "Duplicate User");
	}

	/** Handles login attempts containing invalid credentials. */
	@ExceptionHandler(InvalidCredentialsException.class)
	public ResponseEntity<Map<String, Object>> handleBadCredentials(InvalidCredentialsException ex,
			WebRequest request) {

		return buildErrorResponse(ex, request, HttpStatus.UNAUTHORIZED, "Invalid Credentials");
	}

	/** Handles validation failures caused by invalid request-body data. */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex,
			WebRequest request) {

		Map<String, String> fieldErrors = new HashMap<>();

		ex.getBindingResult().getFieldErrors()
				.forEach(fieldError -> fieldErrors.put(fieldError.getField(), fieldError.getDefaultMessage()));

		Map<String, Object> errorDetails = new HashMap<>();
		errorDetails.put("timestamp", LocalDateTime.now());
		errorDetails.put("message", "Validation failed");
		errorDetails.put("details", request.getDescription(false));
		errorDetails.put("status", HttpStatus.BAD_REQUEST.value());
		errorDetails.put("error", "Bad Request");
		errorDetails.put("fieldErrors", fieldErrors);

		return new ResponseEntity<>(errorDetails, HttpStatus.BAD_REQUEST);
	}

	/** Handles unexpected exceptions that are not handled more specifically. */
	@ExceptionHandler(Exception.class)
	public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex, WebRequest request) {

		return buildErrorResponse(ex, request, HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error");
	}

	/** Builds a common error response body for application exceptions. */
	private ResponseEntity<Map<String, Object>> buildErrorResponse(Exception ex, WebRequest request, HttpStatus status,
			String error) {

		Map<String, Object> errorDetails = new HashMap<>();
		errorDetails.put("timestamp", LocalDateTime.now());
		errorDetails.put("message", ex.getMessage());
		errorDetails.put("details", request.getDescription(false));
		errorDetails.put("status", status.value());
		errorDetails.put("error", error);

		return new ResponseEntity<>(errorDetails, status);
	}
}
