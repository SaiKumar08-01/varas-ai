package com.varas.ai.chat.service.impl;

import java.util.List;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

import com.varas.ai.chat.service.EmbeddingService;

@Service
public class OpenAiEmbeddingService implements EmbeddingService {

	private final EmbeddingModel embeddingModel;

    public OpenAiEmbeddingService(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    @Override
    public List<float[]> embed(List<String> texts) {

        if (texts == null || texts.isEmpty()) {
            return List.of();
        }

        List<float[]> embeddings = embeddingModel.embed(texts);

        return embeddings;
    }

}
