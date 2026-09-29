package com.varas.ai.chat.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.varas.ai.chat.dto.DocumentChunk;
import com.varas.ai.chat.dto.ParsedDocument;
import com.varas.ai.chat.dto.ParsedPage;

@Component
public class DocumentChunker {

	private static final int CHUNK_SIZE = 1000;
	private static final int CHUNK_OVERLAP = 200;

	public List<DocumentChunk> chunk(ParsedDocument document) {
		List<DocumentChunk> chunks = new ArrayList<>();

		int chunkIndex = 0;

		for (ParsedPage page : document.pages()) {
			int start = 0;
			String text = page.content();
			while (start < text.length()) {
				int end = Math.min(start + CHUNK_SIZE, text.length());
				String chunkText = text.substring(start, end).trim();
				if (!chunkText.isBlank()) {
					chunks.add(new DocumentChunk(chunkText, document.fileName(), chunkIndex++, page.pageNumber(), document.contentType()));
				}
				if (end == text.length()) {
					break;
				}
				start = end - CHUNK_OVERLAP;
			}
		}
		return chunks;
	}

}
