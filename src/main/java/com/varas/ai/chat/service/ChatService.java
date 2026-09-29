package com.varas.ai.chat.service;

import com.varas.ai.chat.dto.ChatRequest;
import com.varas.ai.chat.dto.ChatResponse;

public interface ChatService {

	ChatResponse chat(ChatRequest chatRequest);
}
