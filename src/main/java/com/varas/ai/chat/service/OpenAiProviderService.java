package com.varas.ai.chat.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.stereotype.Service;

import com.varas.ai.chat.Provider;
import com.varas.ai.chat.Role;
import com.varas.ai.chat.dto.ChatMessageDto;
import com.varas.ai.chat.dto.ChatResponse;

@Service
public class OpenAiProviderService implements AiProviderService {

	private final ChatClient chatClient;

	public OpenAiProviderService(ChatClient.Builder chatClientBuilder) {
		super();
		this.chatClient = chatClientBuilder.build();
	}

	@Override
	public Provider getProvider() {
		return Provider.OPENAI;
	}

	@Override
	public ChatResponse chat(String context, List<ChatMessageDto> conversationHistory, String model) {

		List<Message> messages = buildPrompt(context, conversationHistory);

		OpenAiChatOptions chatOptions = new OpenAiChatOptions();
		chatOptions.setModel(model);

		Prompt prompt = new Prompt(messages, chatOptions);

		String response = chatClient.prompt(prompt).call().chatResponse().getResult().getOutput().getText();
		ChatResponse chatResponse = new ChatResponse();
		chatResponse.setContent(response);
		chatResponse.setRole(Role.ASSISTANT);
		chatResponse.setModel(model);
		chatResponse.setProvider(Provider.OPENAI);
		return chatResponse;
	}

	private List<Message> buildPrompt(String prompt, List<ChatMessageDto> conversationHistory) {
		List<Message> messages = new ArrayList<>();

		for (ChatMessageDto chatMessageDto : conversationHistory) {
			switch (chatMessageDto.getRole()) {
			case "USER" -> messages.add(new UserMessage(chatMessageDto.getContent()));
			case "ASSISTANR" -> messages.add(new AssistantMessage(chatMessageDto.getContent()));
			case "SYSTEM" -> messages.add(new SystemMessage(chatMessageDto.getContent()));
			}
		}
		messages.add(new UserMessage(prompt));
		return messages;
	}

}
