package com.varas.ai.chat.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.varas.ai.chat.dto.DocumentResponse;
import com.varas.ai.chat.service.DocumentService;

@RestController
@RequestMapping("api/v1/documents")
public class DocumentController {

	private final DocumentService documentService;

	public DocumentController(DocumentService documentService) {
		this.documentService = documentService;
	}

	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<DocumentResponse> upload(@RequestPart("file") MultipartFile file) {
		return ResponseEntity.ok(documentService.upload(file));
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<DocumentResponse> getById(@PathVariable Long id) {
		return ResponseEntity.ok(documentService.getById(id));
	}

}
