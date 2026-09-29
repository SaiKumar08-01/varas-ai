package com.varas.ai.chat.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.varas.ai.auth.dto.DocumentSearchResult;
import com.varas.ai.chat.service.DocumentVectorStore;
import com.varas.ai.chat.service.EmbeddingService;

@Service
public class DocumentSearchService {

	private final EmbeddingService embeddingService;
	private final DocumentVectorStore documentVectorStore;

	public DocumentSearchService(EmbeddingService embeddingService, DocumentVectorStore documentVectorStore) {
		this.embeddingService = embeddingService;
		this.documentVectorStore = documentVectorStore;
	}

	public List<DocumentSearchResult> search(String question, Long userId, List<Long> documentIds, int topK) {
		if (question == null || question.isBlank()) {
			throw new IllegalArgumentException("Question can not be empty");
		}
		if (userId == null) {
			throw new IllegalArgumentException("user Id can not be empty");
		}
		if (documentIds == null || documentIds.isEmpty()) {
			return List.of();
		}

		List<float[]> embeddings = embeddingService.embed(List.of(question));

		if (embeddings == null || embeddings.isEmpty()) {
			return List.of();
		}

		float[] embedding = embeddings.get(0);

		return documentVectorStore.search(userId, documentIds, embedding, topK);
	}
}
