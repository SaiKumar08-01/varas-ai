package com.varas.ai.auth.dto;

import java.util.UUID;

public class AuthResponse {

	private String accessToken;
	
	private String refreshToken;
	
	private String tokenType;
	
	private String email;
	
	private String firstName;
	
	private UUID externalId;

	public AuthResponse(String accessToken, String tokenType, String email, String firstName, UUID externalId) {
		this.accessToken = accessToken;
		this.tokenType = tokenType;
		this.email = email;
		this.firstName = firstName;
		this.externalId = externalId;
	}

	public AuthResponse() {
		// TODO Auto-generated constructor stub
	}

	public String getAccessToken() {
		return accessToken;
	}

	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}

	public String getTokenType() {
		return tokenType;
	}

	public void setTokenType(String tokenType) {
		this.tokenType = tokenType;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public UUID getExternalId() {
		return externalId;
	}

	public void setExternalId(UUID externalId) {
		this.externalId = externalId;
	}

	public String getRefreshToken() {
		return refreshToken;
	}

	public void setRefreshToken(String refreshToken) {
		this.refreshToken = refreshToken;
	}
	
	
}
