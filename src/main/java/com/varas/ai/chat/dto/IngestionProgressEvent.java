package com.varas.ai.chat.dto;

public record IngestionProgressEvent(Long documentId, String stage, Integer progress, String status) {

}
