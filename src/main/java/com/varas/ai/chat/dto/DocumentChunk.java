package com.varas.ai.chat.dto;

public record DocumentChunk(String content, String fileName, int chunkIndex, int pageNumber, String contentType) {

}
