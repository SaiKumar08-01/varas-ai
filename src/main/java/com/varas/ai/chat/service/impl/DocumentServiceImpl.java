package com.varas.ai.chat.service.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.varas.ai.auth.dto.UserPrincipal;
import com.varas.ai.chat.Document;
import com.varas.ai.chat.DocumentStatus;
import com.varas.ai.chat.dto.DocumentResponse;
import com.varas.ai.chat.repository.DocumentRepository;
import com.varas.ai.chat.service.DocumentService;
import com.varas.ai.chat.service.IngestionService;

@Service
public class DocumentServiceImpl implements DocumentService {

	private final DocumentRepository repository;

	private final IngestionService ingestionService;

	public DocumentServiceImpl(DocumentRepository repository, IngestionService ingestionService) {
		this.repository = repository;
		this.ingestionService = ingestionService;
	}

	@Override
	public DocumentResponse upload(MultipartFile file) {

		Document document = new Document();
		document.setContentType(file.getContentType());
		document.setName(file.getOriginalFilename());
		document.setSize(file.getSize());
		document.setStatus(DocumentStatus.PROCESSING);
		document.setStage("QUEUED");
		document.setProgress(0);

		document = repository.save(document);

		UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext().getAuthentication()
				.getPrincipal();

		try {

			Path tempFile = Files.createTempFile("varas-ai", "-" + file.getOriginalFilename());

			file.transferTo(tempFile);

			ingestionService.ingestAsync(document.getId(), tempFile, userPrincipal.getId(), null);

		} catch (IOException e) {

			document.setStatus(DocumentStatus.FAILED);
			document.setStage("FAILED");
			document.setProgress(0);

			repository.save(document);

			throw new RuntimeException("Failed to prepare file for ingestion", e);
		}

//		ingestionService.ingestAsync(document.getId(), file, userPrincipal.getId(), null);

		return new DocumentResponse(document.getId(), file.getOriginalFilename(), document.getStatus().name());
	}

	@Override
	public DocumentResponse getById(Long id) {
		Document document = repository.findById(id).orElseThrow();
		return new DocumentResponse(document.getId(), document.getName(), document.getStatus().name());
	}

}
