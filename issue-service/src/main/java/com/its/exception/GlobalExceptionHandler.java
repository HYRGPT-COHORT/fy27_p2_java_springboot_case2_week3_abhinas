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

/** Provides centralized REST exception handling for the Issue Service. */
@RestControllerAdvice
public class GlobalExceptionHandler {

	/** Converts an issue-not-found exception into a standardized 404 response. */
	@ExceptionHandler(IssueNotFoundException.class)
	public ResponseEntity<Map<String, Object>> handleNotFound(IssueNotFoundException ex, WebRequest request) {

		return buildErrorResponse(ex, request, HttpStatus.NOT_FOUND, "Resource Not Found");
	}

	/** Converts validation failures into a 400 response containing field-level errors. */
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

	/** Converts unexpected exceptions into a standardized 500 response. */
	@ExceptionHandler(Exception.class)
	public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex, WebRequest request) {

		return buildErrorResponse(ex, request, HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error");
	}

	/** Builds a standardized error response containing status and request details. */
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