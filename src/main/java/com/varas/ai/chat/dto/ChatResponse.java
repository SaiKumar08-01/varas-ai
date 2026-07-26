package com.varas.ai.chat.dto;

import java.util.UUID;

import com.varas.ai.chat.Provider;
import com.varas.ai.chat.Role;

public class ChatResponse {

	private UUID conversationId;
	
	private String content;
	
	private Provider provider;
	
	private Role role;
	
	private String model;

	public ChatResponse(UUID conversationId, String content, Provider provider, Role role, String model) {
		this.conversationId = conversationId;
		this.content = content;
		this.provider = provider;
		this.role = role;
		this.model = model;
	}

	public ChatResponse(UUID conversationId, String content) {
		this.conversationId = conversationId;
		this.content = content;
	}

	public ChatResponse() {
		// TODO Auto-generated constructor stub
	}

	public UUID getConversationId() {
		return conversationId;
	}

	public void setConversationId(UUID conversarionId) {
		this.conversationId = conversarionId;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public Provider getProvider() {
		return provider;
	}

	public void setProvider(Provider provider) {
		this.provider = provider;
	}

	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}

	public String getModel() {
		return model;
	}

	public void setModel(String model) {
		this.model = model;
	}
	
}
