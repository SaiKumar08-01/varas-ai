package com.varas.ai.chat.controller;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.varas.ai.chat.service.VectorStoreService;

@RestController
@RequestMapping("api/v1/vector-store/test")
public class VectorStoreTestController {

	private final VectorStoreService vectorStoreService;

	public VectorStoreTestController(VectorStoreService vectorStoreService) {
		this.vectorStoreService = vectorStoreService;
	}

	@GetMapping("/add")
	public ResponseEntity<String> addDocument() {
		vectorStoreService.addDocument();
		return ResponseEntity.ok("Document ingested successfully.");
	}

	@GetMapping("/search")
	public ResponseEntity<List<Document>> searchDocument(@RequestParam String query) {
		return ResponseEntity.ok(vectorStoreService.search(query));
	}
}
