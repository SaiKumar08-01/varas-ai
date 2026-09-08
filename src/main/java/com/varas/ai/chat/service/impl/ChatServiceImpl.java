package com.varas.ai.chat.service.impl;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.varas.ai.auth.dto.UserPrincipal;
import com.varas.ai.chat.Chat;
import com.varas.ai.chat.ChatMessage;
import com.varas.ai.chat.Provider;
import com.varas.ai.chat.Role;
import com.varas.ai.chat.dto.ChatMessageDto;
import com.varas.ai.chat.dto.ChatRequest;
import com.varas.ai.chat.dto.ChatResponse;
import com.varas.ai.chat.dto.DocumentChunk;
import com.varas.ai.chat.dto.ParsedDocument;
import com.varas.ai.chat.repository.ChatMessageRepository;
import com.varas.ai.chat.repository.ChatRepository;
import com.varas.ai.chat.service.AiProviderFactory;
import com.varas.ai.chat.service.AiProviderService;
import com.varas.ai.chat.service.ChatService;
import com.varas.ai.chat.service.DocumentIngestionService;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ChatServiceImpl implements ChatService {
	
	private static final Logger log =
            LoggerFactory.getLogger(ChatServiceImpl.class);

	private final AiProviderFactory aiProviderFactory;

	private final ChatRepository chatRepository;

	private final ChatMessageRepository chatMessageRepository;
	
//	private final DefaultDocumentParser defaultDocumentParser;
//	
//	private final DocumentChunker chunker;
	
	private final DocumentIngestionService documentIngestionService;

	public ChatServiceImpl(AiProviderFactory aiProviderFactory, ChatRepository chatRepository,
			ChatMessageRepository chatMessageRepository, DocumentIngestionService documentIngestionService) {
		this.aiProviderFactory = aiProviderFactory;
		this.chatRepository = chatRepository;
		this.chatMessageRepository = chatMessageRepository;
		this.documentIngestionService = documentIngestionService;
	}

	@Override
	@Transactional
	public ChatResponse chat(ChatRequest chatRequest, List<MultipartFile> files) {
		String model = chatRequest.getModel();
		String prompt = chatRequest.getPrompt();
		Provider provider = Provider.valueOf(chatRequest.getProvider());
//		UserPrincipal user = (UserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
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

		if (!files.isEmpty()) {
			for (MultipartFile file : files) {
				
				documentIngestionService.ingest(file, chat.getId(), chat.getCreatedBy(), 0);
//				ParsedDocument parsedDocument = defaultDocumentParser.parse(file);
//				List<DocumentChunk> chunks = chunker.chunk(parsedDocument);
//				log.info(
//			            "Parsed file: {}, content length: {}, content: {}",
//			            parsedDocument.fileName(),
//			            parsedDocument.content().length(),
//			            parsedDocument.content()
//			    );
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
