package com.varas.ai.chat.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.varas.ai.auth.dto.IngestionProperties;
import com.varas.ai.chat.Document;
import com.varas.ai.chat.DocumentStatus;
import com.varas.ai.chat.dto.DocumentChunk;
import com.varas.ai.chat.dto.IngestionProgressEvent;
import com.varas.ai.chat.dto.ParsedDocument;
import com.varas.ai.chat.repository.DocumentRepository;

@Service
public class IngestionService {

	private final DocumentRepository documentRepository;
	private final IngestionEventService eventService;
	private final DocumentParser documentParser;
	private final DocumentChunker documentChunker;
	private final EmbeddingService embeddingService;
	private final DocumentVectorStore documentVectorStore;

	private final IngestionProperties ingestionProperties;
	private final ExecutorService ingestionBatchExecutor;

	public IngestionService(DocumentRepository documentRepository, IngestionEventService eventService,
			DocumentParser documentParser, DocumentChunker documentChunker, EmbeddingService embeddingService,
			DocumentVectorStore documentVectorStore, IngestionProperties ingestionProperties,
			ExecutorService ingestionBatchExecutor) {
		this.documentRepository = documentRepository;
		this.eventService = eventService;
		this.documentParser = documentParser;
		this.documentChunker = documentChunker;
		this.embeddingService = embeddingService;
		this.documentVectorStore = documentVectorStore;
		this.ingestionProperties = ingestionProperties;
		this.ingestionBatchExecutor = ingestionBatchExecutor;
	}

	@Async
	public void ingestAsync(Long documentId, Path filePath, Long userId, Long chatId) {

		try {

			// -----------------------------------------
			// 1. PARSING
			// -----------------------------------------

			updateProgress(documentId, "PARSING", 10);

//			ParsedDocument parsedDocument = documentParser.parse(file);
			
			ParsedDocument parsedDocument =
			        documentParser.parse(filePath);

			// -----------------------------------------
			// 2. CHUNKING
			// -----------------------------------------

			updateProgress(documentId, "CHUNKING", 30);

			List<DocumentChunk> chunks = documentChunker.chunk(parsedDocument);

			if (chunks.isEmpty()) {
				throw new IllegalStateException("No chunks generated for document: " + documentId);
			}

			// -----------------------------------------
			// 3. CREATE BATCHES
			// -----------------------------------------

			List<List<DocumentChunk>> batches = createBatches(chunks, ingestionProperties.batchSize());

			// -----------------------------------------
			// 4. EMBEDDING + INDEXING
			// -----------------------------------------

			updateProgress(documentId, "EMBEDDING", 35);

			processBatches(documentId, userId, batches);

			// -----------------------------------------
			// 5. READY
			// -----------------------------------------

			updateProgress(documentId, "READY", 100);

		} catch (Exception e) {

			updateProgress(documentId, "FAILED", 0);

			e.printStackTrace();
		} finally {
		    try {
		        Files.deleteIfExists(filePath);
		    } catch (IOException e) {
		        e.printStackTrace();
		    }
		}
	}

	private void updateProgress(Long documentId, String stage, int progress) {
		Document document = documentRepository.findById(documentId).orElseThrow();

		document.setStage(stage);
		document.setProgress(progress);

		document.setStatus("READY".equalsIgnoreCase(stage) ? DocumentStatus.READY
				: ("FAILED".equalsIgnoreCase(stage) ? DocumentStatus.FAILED : DocumentStatus.PROCESSING));

		documentRepository.save(document);

		eventService.publish(new IngestionProgressEvent(documentId, stage, progress, document.getStatus().name()));
	}

	private void processBatches(Long documentId, Long userId, List<List<DocumentChunk>> batches) {

		List<CompletableFuture<Void>> futures = new ArrayList<>();

		AtomicInteger completedBatches = new AtomicInteger(0);

		int totalBatches = batches.size();

		for (List<DocumentChunk> batch : batches) {

			CompletableFuture<Void> future = CompletableFuture.runAsync(
					() -> processBatch(documentId, userId, batch, completedBatches, totalBatches),
					ingestionBatchExecutor);

			futures.add(future);
		}

		CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
	}

	private void processBatch(Long documentId, Long userId, List<DocumentChunk> batch, AtomicInteger completedBatches,
			int totalBatches) {

		List<String> texts = batch.stream().map(DocumentChunk::content).toList();

		List<float[]> embeddings = embeddingService.embed(texts);

		if (embeddings.size() != batch.size()) {
			throw new IllegalStateException("Embedding count does not match chunk count for document " + documentId);
		}

		documentVectorStore.saveBatch(documentId, userId, batch, embeddings);

		// Batch successfully completed
		int completed = completedBatches.incrementAndGet();

		int progress = 35 + (completed * 55 / totalBatches);

		updateProgress(documentId, "EMBEDDING", progress);
	}

	private List<List<DocumentChunk>> createBatches(List<DocumentChunk> chunks, int batchSize) {

		if (batchSize <= 0) {
			throw new IllegalArgumentException("Batch size must be greater than zero");
		}

		List<List<DocumentChunk>> batches = new ArrayList<>();

		for (int i = 0; i < chunks.size(); i += batchSize) {

			int end = Math.min(i + batchSize, chunks.size());

			batches.add(chunks.subList(i, end));
		}

		return batches;
	}

}
