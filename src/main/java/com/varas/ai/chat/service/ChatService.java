package com.varas.ai.chat.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.varas.ai.chat.dto.ChatRequest;
import com.varas.ai.chat.dto.ChatResponse;

public interface ChatService {

	ChatResponse chat(ChatRequest chatRequest, List<MultipartFile> files);
}
