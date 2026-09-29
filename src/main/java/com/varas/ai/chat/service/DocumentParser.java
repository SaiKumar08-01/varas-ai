package com.varas.ai.chat.service;

import java.io.InputStream;
import java.nio.file.Path;

import org.springframework.web.multipart.MultipartFile;

import com.varas.ai.chat.dto.ParsedDocument;

public interface DocumentParser {

	ParsedDocument parse(Path filePath);
	
	boolean supports(String contentType);
	
}
