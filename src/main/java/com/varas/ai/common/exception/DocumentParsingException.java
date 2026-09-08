package com.varas.ai.common.exception;

import java.io.IOException;

public class DocumentParsingException extends RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 3376336014851845483L;

	public DocumentParsingException(String message, IOException e) {
		super(message, e);
	}
}
