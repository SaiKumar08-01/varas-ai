package com.varas.ai.common.exception;

import org.springframework.security.core.AuthenticationException;

public class InvalidAccessTokenException extends AuthenticationException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1989524057116303668L;
	
	public InvalidAccessTokenException(String message) {
		super(message);
	}

}
