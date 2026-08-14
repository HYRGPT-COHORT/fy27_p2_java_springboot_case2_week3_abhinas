package com.its.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/** Provides centralized exception handling for REST controller errors. */
@RestControllerAdvice
public class GlobalExceptionHandler {

	/** Handles exceptions raised when a project cannot be found. */
	@ExceptionHandler(ProjectNotFoundException.class)
	public ResponseEntity<Map<String, Object>> handleNotFound(ProjectNotFoundException ex, WebRequest request) {

		return buildErrorResponse(ex, request, HttpStatus.NOT_FOUND, "Project Not Found");
	}

	/** Handles validation errors raised for invalid request data. */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex,
			WebRequest request) {

		Map<String, String> fieldErrors = new HashMap<>();

		for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
			fieldErrors.put(fieldError.getField(), fieldError.getDefaultMessage());
		}

		Map<String, Object> errorDetails = new HashMap<>();
		errorDetails.put("timestamp", LocalDateTime.now());
		errorDetails.put("message", "Validation failed");
		errorDetails.put("details", request.getDescription(false));
		errorDetails.put("status", HttpStatus.BAD_REQUEST.value());
		errorDetails.put("error", "Bad Request");
		errorDetails.put("fieldErrors", fieldErrors);

		return new ResponseEntity<>(errorDetails, HttpStatus.BAD_REQUEST);
	}

	/** Handles requests for resources that cannot be found. */
	@ExceptionHandler(NoResourceFoundException.class)
	public ResponseEntity<Map<String, Object>> handleResourceNotFound(NoResourceFoundException ex, WebRequest request) {

		return buildErrorResponse(ex, request, HttpStatus.NOT_FOUND, "Resource Not Found");
	}

	/** Handles unexpected exceptions that are not specifically mapped. */
	@ExceptionHandler(Exception.class)
	public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex, WebRequest request) {

		return buildErrorResponse(ex, request, HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error");
	}

	/** Builds a standardized error response containing error and request details. */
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