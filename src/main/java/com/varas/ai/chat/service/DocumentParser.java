package com.varas.ai.chat.service;

import org.springframework.web.multipart.MultipartFile;

import com.varas.ai.chat.dto.ParsedDocument;

public interface DocumentParser {

	ParsedDocument parse(MultipartFile file);
	
	boolean supports(String contentType);
	
}
