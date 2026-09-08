package com.varas.ai.chat.controller;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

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

	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ChatResponse> chat(@Valid @RequestPart("chatRequest") ChatRequest chatRequest,
			@RequestPart("files") List<MultipartFile> files) {
		return ResponseEntity.ok(chatService.chat(chatRequest, files));
	}

}
