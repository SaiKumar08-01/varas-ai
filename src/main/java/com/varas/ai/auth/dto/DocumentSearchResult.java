package com.varas.ai.auth.dto;

public record DocumentSearchResult(float score, Long documentId, String fileName, int chunkIndex, int pageNumber,
		String content) {

}
