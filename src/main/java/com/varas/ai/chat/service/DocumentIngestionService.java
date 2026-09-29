package com.varas.ai.chat.service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.varas.ai.auth.dto.IngestionProperties;
import com.varas.ai.chat.dto.DocumentChunk;
import com.varas.ai.chat.dto.ParsedDocument;

@Service
public class DocumentIngestionService {

	private final DocumentChunker documentChunker;
	private final DocumentParser documentParser;
	private final EmbeddingService embeddingService;
	private final DocumentVectorStore documentVectorStore;
	private final IngestionProperties ingestionProperties;
	private final ExecutorService executorService;

	public DocumentIngestionService(DocumentParser documentParser, DocumentChunker documentChunker,
			EmbeddingService embeddingService, DocumentVectorStore documentVectorStore,
			IngestionProperties ingestionProperties, ExecutorService executorService) {
		this.documentParser = documentParser;
		this.documentChunker = documentChunker;
		this.ingestionProperties = ingestionProperties;
		this.embeddingService = embeddingService;
		this.documentVectorStore = documentVectorStore;
		this.executorService = executorService;
	}

	public void ingest(MultipartFile file, Long chatId, Long userId, Long documentId) {
//		ParsedDocument parsedDocument = documentParser.parse(file);
//		List<DocumentChunk> chunks = documentChunker.chunk(parsedDocument);
		List<DocumentChunk> chunks = null;

		if (chunks.isEmpty()) {
			return;
		}

		List<List<DocumentChunk>> batches = createBatches(chunks, ingestionProperties.batchSize());

		List<CompletableFuture<Void>> futures = new ArrayList<>();

		for (List<DocumentChunk> batch : batches) {
			CompletableFuture<Void> future = CompletableFuture.runAsync(() -> processBatch(documentId, userId, batch),
					executorService);
			futures.add(future);
		}

		CompletableFuture.anyOf(futures.toArray(new CompletableFuture[0])).join();

	}

	private void processBatch(Long documentId, Long userId, List<DocumentChunk> batch) {

		List<String> texts = batch.stream().map(DocumentChunk::content).toList();

		List<float[]> embeddings = embeddingService.embed(texts);

		if (embeddings.size() != batch.size()) {
			throw new IllegalStateException("Embedding count does not match chunk count");
		}

		documentVectorStore.saveBatch(documentId, userId, batch, embeddings);

	}

	private List<List<DocumentChunk>> createBatches(List<DocumentChunk> chunks, int batchSize) {
		List<List<DocumentChunk>> batches = new ArrayList<>();
		for (int i = 0; i < chunks.size(); i += batchSize) {

			int end = Math.min(i + batchSize, chunks.size());

			batches.add(chunks.subList(i, end));
		}
		return batches;
	}

}
