package com.varas.ai.chat.service;

import java.util.List;

import com.varas.ai.auth.dto.DocumentSearchResult;
import com.varas.ai.chat.Provider;
import com.varas.ai.chat.dto.ChatMessageDto;
import com.varas.ai.chat.dto.ChatResponse;

public interface AiProviderService {

	Provider getProvider();

	ChatResponse chat(String prompt, List<ChatMessageDto> conversationHistory, List<DocumentSearchResult> searchResult,
			String model);

	String rewrite(List<ChatMessageDto> history, String question);

}
