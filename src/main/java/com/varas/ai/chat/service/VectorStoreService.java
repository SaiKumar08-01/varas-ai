package com.varas.ai.chat.service;

import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

@Service
public class VectorStoreService {

	private final VectorStore vectorStore;
	
	public VectorStoreService(VectorStore vectorStore) {
		this.vectorStore = vectorStore;
	}
	
	public void addDocument() {
		Document document = new Document("Spring Boot is a Java framework used to build production-ready applications.",
				Map.of("userId", "test-user", "chatId", "test-chat", "documentId", "test-document", "pageNumber", 1));
		vectorStore.add(List.of(document));
	}
	
	public List<Document> search(String query) {
		return vectorStore.similaritySearch(SearchRequest.builder().query(query).filterExpression("userId == 'test-user'").topK(5).build());
	}
	
}
