package com.varas.ai.chat.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.varas.ai.chat.Document;
import com.varas.ai.chat.DocumentStatus;
import com.varas.ai.chat.dto.IngestionProgressEvent;
import com.varas.ai.chat.repository.DocumentRepository;

@Service
public class IngestionService {

	private final DocumentRepository documentRepository;

	private final IngestionEventService eventService;

	public IngestionService(DocumentRepository documentRepository, IngestionEventService eventService) {
		this.documentRepository = documentRepository;
		this.eventService = eventService;
	}

	@Async
	public void ingestAsync(Long documentId) {

		try {
			updateProgress(documentId, "PARSING", 10);
			Thread.sleep(2000);
			updateProgress(documentId, "CHUNKING", 30);
			Thread.sleep(2000);
			updateProgress(documentId, "EMBEDDING", 60);
			Thread.sleep(3000);
			updateProgress(documentId, "INDEXING", 90);
			Thread.sleep(2000);
			updateProgress(documentId, "READY", 100);
		} catch (InterruptedException e) {
			updateProgress(documentId, "FAILED", 0);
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

}
