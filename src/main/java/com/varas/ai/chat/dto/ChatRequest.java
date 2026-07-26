package com.varas.ai.chat.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ChatRequest {

	private UUID conversationId;

	@NotNull
	@NotBlank
	private String prompt;

	@NotNull
	@NotBlank
	private String provider;

	@NotNull
	private String model;

	public ChatRequest(UUID conversationId, String prompt, String provider, String model) {
		this.conversationId = conversationId;
		this.prompt = prompt;
		this.provider = provider;
		this.model = model;
	}

	public UUID getConversationId() {
		return conversationId;
	}

	public void setConversationId(UUID conversationId) {
		this.conversationId = conversationId;
	}

	public String getPrompt() {
		return prompt;
	}

	public void setPrompt(String prompt) {
		this.prompt = prompt;
	}

	public String getProvider() {
		return provider;
	}

	public void setProvider(String provider) {
		this.provider = provider;
	}

	public String getModel() {
		return model;
	}

	public void setModel(String model) {
		this.model = model;
	}

}
