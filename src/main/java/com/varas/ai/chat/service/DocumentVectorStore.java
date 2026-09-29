package com.varas.ai.chat.service;

import java.util.List;

import com.varas.ai.auth.dto.DocumentSearchResult;
import com.varas.ai.chat.dto.DocumentChunk;

public interface DocumentVectorStore {

	void saveBatch(Long documentId, Long userId, List<DocumentChunk> chunks, List<float[]> embeddings);

	List<DocumentSearchResult> search(Long userId, List<Long> documentIds, float[] queryEmbedding, int topK);

}
