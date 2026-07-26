package com.varas.ai.chat.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.varas.ai.chat.dto.ChatRequest;
import com.varas.ai.chat.dto.ChatResponse;
import com.varas.ai.chat.service.ChatService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("api/v1/chat")
public class ChatController {
	
	private final ChatService chatService;

	public ChatController(ChatService chatService) {
		super();
		this.chatService = chatService;
	}

	@PostMapping()
	public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest chatRequest) {
		return ResponseEntity.ok(chatService.chat(chatRequest));
	}
	
}
