package com.varas.ai.chat.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.varas.ai.chat.dto.DocumentChunk;
import com.varas.ai.chat.dto.ParsedDocument;

@Service
public class DocumentIngestionService {

	private final DocumentChunker documentChunker;
	
	private final DocumentParser documentParser;
	
	public DocumentIngestionService(DocumentParser documentParser, DocumentChunker documentChunker) {
		this.documentParser = documentParser;
		this.documentChunker = documentChunker;
	}
	
	public void ingest(MultipartFile file, Long chatId, Long userId, int documentId) {
		ParsedDocument parsedDocument = documentParser.parse(file);
		List<DocumentChunk> chunks = documentChunker.chunk(parsedDocument);
	}
	
}
