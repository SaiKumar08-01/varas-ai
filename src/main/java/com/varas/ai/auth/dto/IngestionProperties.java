package com.varas.ai.auth.dto;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.rag.ingestion")
public record IngestionProperties(int batchSize,
        int parallelism) {

}
