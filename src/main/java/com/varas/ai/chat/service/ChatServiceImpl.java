package com.varas.ai.chat.service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.varas.ai.chat.Chat;
import com.varas.ai.chat.ChatMessage;
import com.varas.ai.chat.Provider;
import com.varas.ai.chat.Role;
import com.varas.ai.chat.dto.ChatMessageDto;
import com.varas.ai.chat.dto.ChatRequest;
import com.varas.ai.chat.dto.ChatResponse;
import com.varas.ai.chat.repository.ChatMessageRepository;
import com.varas.ai.chat.repository.ChatRepository;

import jakarta.transaction.Transactional;

@Service
public class ChatServiceImpl implements ChatService {

	private final AiProviderFactory aiProviderFactory;

	private final ChatRepository chatRepository;

	private final ChatMessageRepository chatMessageRepository;

	public ChatServiceImpl(AiProviderFactory aiProviderFactory, ChatRepository chatRepository,
			ChatMessageRepository chatMessageRepository) {
		this.aiProviderFactory = aiProviderFactory;
		this.chatRepository = chatRepository;
		this.chatMessageRepository = chatMessageRepository;
	}

	@Override
	@Transactional
	public ChatResponse chat(ChatRequest chatRequest) {
		String model = chatRequest.getModel();
		String prompt = chatRequest.getPrompt();
		Provider provider = Provider.valueOf(chatRequest.getProvider());
		List<ChatMessageDto> historyDtos = Collections.emptyList();
		Chat chat;
		if (chatRequest.getConversationId() == null) {
			chat = new Chat();
			chat.setTitle("New Chat");
			chatRepository.save(chat);
		} else {
			Optional<Chat> optionalChat = chatRepository.findByConversationId(chatRequest.getConversationId());
			if (optionalChat.isEmpty()) {
				chat = new Chat();
				chat.setTitle("New Chat");
				chatRepository.save(chat);
			} else {
				chat = optionalChat.get();
				List<ChatMessage> chatMessages = chatMessageRepository
						.findByChatConversationIdOrderByCreatedAtAsc(chat.getConversationId());
				historyDtos = chatMessages.stream()
						.map(message -> new ChatMessageDto(message.getRole().name(), message.getContent())).toList();
			}
		}

		AiProviderService providerService = aiProviderFactory.getProvider(provider);
		ChatResponse chatResponse = providerService.chat(prompt, historyDtos, model);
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
