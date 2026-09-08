package com.varas.ai.common.exception;

import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.varas.ai.auth.dto.ApiErrorResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(InvalidCredentialsException.class)
	public ResponseEntity<ApiErrorResponse> handleInvalidCredentials(InvalidCredentialsException ex) {

		return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
				.body(new ApiErrorResponse(HttpStatus.UNAUTHORIZED.value(), ex.getMessage(), Instant.now()));
	}

	@ExceptionHandler(UserAlreadyExistsException.class)
	public ResponseEntity<ApiErrorResponse> handleUserAlreadyExistsException(UserAlreadyExistsException ex) {
		return ResponseEntity.status(HttpStatus.CONFLICT)
				.body(new ApiErrorResponse(HttpStatus.CONFLICT.value(), ex.getMessage(), Instant.now()));
	}
	
//	@ExceptionHandler(InvalidAccessTokenException.class)
//	public ResponseEntity<ApiErrorResponse> handleInvalidAccessTokenException(InvalidAccessTokenException ex) {
//		return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//				.body(new ApiErrorResponse(HttpStatus.UNAUTHORIZED.value(), ex.getMessage(), Instant.now()));
//	}
	
	@ExceptionHandler(DocumentParsingException.class)
	public ResponseEntity<ApiErrorResponse> handleDocumentParsingException(DocumentParsingException ex) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
				.body(new ApiErrorResponse(HttpStatus.BAD_REQUEST.value(), ex.getMessage(), Instant.now()));
	}
	
	@ExceptionHandler(UnsupportedDocumentTypeException.class)
	public ResponseEntity<ApiErrorResponse> handleUnsupportedDocumentTypeException(
			UnsupportedDocumentTypeException ex) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
				.body(new ApiErrorResponse(HttpStatus.BAD_REQUEST.value(), ex.getMessage(), Instant.now()));
	}

}
