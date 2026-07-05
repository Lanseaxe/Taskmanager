package com.example.taskmanager.exception;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponse(
		LocalDateTime timestamp,
		int status,
		String error,
		String message,
		Map<String, String> validationErrors
) {

	public static ErrorResponse of(int status, String error, String message) {
		return new ErrorResponse(LocalDateTime.now(), status, error, message, null);
	}

	public static ErrorResponse validation(int status, String error, String message, Map<String, String> errors) {
		return new ErrorResponse(LocalDateTime.now(), status, error, message, errors);
	}
}
