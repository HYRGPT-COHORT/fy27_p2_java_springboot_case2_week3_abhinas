package com.its.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import io.swagger.v3.oas.annotations.Hidden;

@Hidden
@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(UserNotFoundException.class)
	public ResponseEntity<Map<String, Object>> handleNotFound(UserNotFoundException ex, WebRequest request) {

		return buildErrorResponse(ex, request, HttpStatus.NOT_FOUND, "User Not Found");
	}

	@ExceptionHandler(DuplicateUserException.class)
	public ResponseEntity<Map<String, Object>> handleDuplicate(DuplicateUserException ex, WebRequest request) {

		return buildErrorResponse(ex, request, HttpStatus.CONFLICT, "Duplicate User");
	}

	@ExceptionHandler(InvalidCredentialsException.class)
	public ResponseEntity<Map<String, Object>> handleBadCredentials(InvalidCredentialsException ex,
			WebRequest request) {

		return buildErrorResponse(ex, request, HttpStatus.UNAUTHORIZED, "Invalid Credentials");
	}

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

	@ExceptionHandler(Exception.class)
	public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex, WebRequest request) {

		return buildErrorResponse(ex, request, HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error");
	}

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
