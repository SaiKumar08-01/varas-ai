package com.varas.ai.chat.service;

import org.springframework.web.multipart.MultipartFile;

import com.varas.ai.chat.dto.DocumentResponse;

public interface DocumentService {

	DocumentResponse upload(MultipartFile file);
	
	DocumentResponse getById(Long id);
}
