package com.varas.ai.auth;

public interface AuthenticationTokenService {

	String generateAccessToken();
	
	String generateRefreshToken();
	
	String hashToken(String token);
	
}
