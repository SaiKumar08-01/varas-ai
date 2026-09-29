package com.varas.ai.chat.service.impl;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.varas.ai.auth.dto.DocumentSearchResult;
import com.varas.ai.auth.dto.UserPrincipal;
import com.varas.ai.chat.Chat;
import com.varas.ai.chat.ChatMessage;
import com.varas.ai.chat.Provider;
import com.varas.ai.chat.Role;
import com.varas.ai.chat.dto.ChatMessageDto;
import com.varas.ai.chat.dto.ChatRequest;
import com.varas.ai.chat.dto.ChatResponse;
import com.varas.ai.chat.repository.ChatMessageRepository;
import com.varas.ai.chat.repository.ChatRepository;
import com.varas.ai.chat.service.AiProviderFactory;
import com.varas.ai.chat.service.AiProviderService;
import com.varas.ai.chat.service.ChatService;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ChatServiceImpl implements ChatService {

	private static final Logger log = LoggerFactory.getLogger(ChatServiceImpl.class);

	private final AiProviderFactory aiProviderFactory;

	private final ChatRepository chatRepository;

	private final ChatMessageRepository chatMessageRepository;

	private final DocumentSearchService documentSearchService;

	public ChatServiceImpl(AiProviderFactory aiProviderFactory, ChatRepository chatRepository,
			ChatMessageRepository chatMessageRepository, DocumentSearchService documentSearchService) {
		this.aiProviderFactory = aiProviderFactory;
		this.chatRepository = chatRepository;
		this.chatMessageRepository = chatMessageRepository;
		this.documentSearchService = documentSearchService;
	}

	@Override
	@Transactional
	public ChatResponse chat(ChatRequest chatRequest) {
		String model = chatRequest.getModel();
		String prompt = chatRequest.getPrompt();
		Provider provider = Provider.valueOf(chatRequest.getProvider());
		UserPrincipal user = (UserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
		List<ChatMessageDto> historyDtos = Collections.emptyList();
		Chat chat;
		if (chatRequest.getConversationId() == null) {
			chat = new Chat();
			chat.setTitle("New Chat");
			chatRepository.save(chat);
			log.info("New chat created-chatId" + chat.getId() + " -- " + Instant.now());
		} else {
			Optional<Chat> optionalChat = chatRepository.findByConversationId(chatRequest.getConversationId());
			if (optionalChat.isEmpty()) {
				chat = new Chat();
				chat.setTitle("New Chat");
				chatRepository.save(chat);
				log.info("New chat created. ChatId: " + chat.getId() + " -- " + Instant.now());
			} else {
				chat = optionalChat.get();
				List<ChatMessage> chatMessages = chatMessageRepository
						.findByChatConversationIdOrderByCreatedAtAsc(chat.getConversationId());
				historyDtos = chatMessages.stream()
						.map(message -> new ChatMessageDto(message.getRole().name(), message.getContent())).toList();
				log.info("Chat history fetched for the chat: " + chat.getId() + "/" + chat.getTitle());
			}
		}
		
		AiProviderService providerService = aiProviderFactory.getProvider(provider);
		log.info("Provider: " + providerService.getProvider());

		List<Long> documentIds = chatRequest.getDocumentIds();
		List<DocumentSearchResult> documentSearchResults = List.of();

		if (documentIds != null && !documentIds.isEmpty()) {
			String searchQuery = providerService.rewrite(historyDtos, prompt);
			log.info("Document search query: " + searchQuery);

			documentSearchResults = documentSearchService.search(searchQuery, user.getId(),
					chatRequest.getDocumentIds(), 5);
			log.info("Relevant documents found: " + documentSearchResults.size());
		}

		ChatResponse chatResponse = providerService.chat(prompt, historyDtos, documentSearchResults, model);
		saveUserPrompt(chat, prompt);

		saveAssistantResponse(chat, provider, model, chatResponse);
		chatResponse.setConversationId(chat.getConversationId());
		return chatResponse;
	}

	private void saveAssistantResponse(Chat chat, Provider provider, String model, ChatResponse chatResponse) {
		ChatMessage asstMessage = new ChatMessage();
		asstMessage.setChat(chat);
		asstMessage.setContent(chatResponse.getContent());
		asstMessage.setModel(model);
		asstMessage.setProvider(provider);
		asstMessage.setRole(Role.ASSISTANT);
		chatMessageRepository.save(asstMessage);
	}

	private void saveUserPrompt(Chat chat, String prompt) {
		ChatMessage userMessage = new ChatMessage();
		userMessage.setChat(chat);
		userMessage.setContent(prompt);
		userMessage.setRole(Role.USER);
		chatMessageRepository.save(userMessage);
	}

}
