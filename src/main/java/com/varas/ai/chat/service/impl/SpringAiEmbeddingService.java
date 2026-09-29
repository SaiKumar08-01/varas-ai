package com.varas.ai.chat.service.impl;

import java.util.List;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

import com.varas.ai.chat.service.EmbeddingService;

//@Service
public class SpringAiEmbeddingService{

	private final EmbeddingModel embeddingModel;
	
	public SpringAiEmbeddingService(EmbeddingModel embeddingModel) {
		this.embeddingModel = embeddingModel;
	}
	
	public List<float[]> embed(List<String> texts) {
		// TODO Auto-generated method stub
		return embeddingModel.embed(texts);
	}

}
