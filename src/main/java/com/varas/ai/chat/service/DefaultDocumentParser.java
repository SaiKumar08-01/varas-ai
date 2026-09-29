package com.varas.ai.chat.service;

import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.varas.ai.chat.dto.ParsedDocument;
import com.varas.ai.common.exception.UnsupportedDocumentTypeException;

@Component
public class DefaultDocumentParser {

	private final List<DocumentParser> parsers;
	
	public DefaultDocumentParser(List<DocumentParser> parsers) {
		this.parsers = parsers;
	}
	
	public ParsedDocument parse(MultipartFile file) {
		return null;
//		return parsers.stream().filter(parser -> parser.supports(file.getContentType())).findFirst()
//				.orElseThrow(
//						() -> new UnsupportedDocumentTypeException("Unsupported file type: " + file.getContentType()))
//				.parse(file);
	}
	
}
