package com.varas.ai.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.stereotype.Service;

@Service
public class AuthenticationTokenServiceImpl implements AuthenticationTokenService {

	private static final SecureRandom SECURE_RANDOM = new SecureRandom();

	private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();

	public String generateAccessToken() {
		byte[] randomBytes = new byte[32]; // 256 bits
		SECURE_RANDOM.nextBytes(randomBytes);
		return ENCODER.encodeToString(randomBytes);
	}

	public String generateRefreshToken() {
		byte[] randomBytes = new byte[64]; // 512 bits
		SECURE_RANDOM.nextBytes(randomBytes);
		return ENCODER.encodeToString(randomBytes);
	}

	public String hashToken(String token) {

		try {

			MessageDigest digest = MessageDigest.getInstance("SHA-256");

			byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));

			return HexFormat.of().formatHex(hash);

		} catch (NoSuchAlgorithmException ex) {
			throw new IllegalStateException("SHA-256 algorithm not available.", ex);
		}
	}

}
