package com.varas.ai.auth.dto;

public record RefreshTokenResponse(String accessToken, String refreshToken) {

	public RefreshTokenResponse(String accessToken, String refreshToken) {
		this.accessToken = accessToken;
		this.refreshToken = refreshToken;
	}

}
