package com.varas.ai.auth;

import java.time.Duration;
import java.time.Instant;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.varas.ai.auth.dto.AuthResponse;
import com.varas.ai.auth.dto.LoginRequest;
import com.varas.ai.auth.dto.SignupRequest;
import com.varas.ai.auth.dto.SignupResponse;
import com.varas.ai.common.exception.InvalidCredentialsException;
import com.varas.ai.common.exception.UserAlreadyExistsException;
import com.varas.ai.user.Role;
import com.varas.ai.user.User;
import com.varas.ai.user.UserRepository;

import jakarta.servlet.http.HttpServletRequest;
import nl.basjes.parse.useragent.UserAgent;
import nl.basjes.parse.useragent.UserAgentAnalyzer;

@Service
public class AuthService {

	private static final String BEARER = "Bearer";

	private final UserRepository userRepo;

	private final PasswordEncoder passwordEncoder;

	private final AuthenticationTokenService tokenService;

	private final UserSessionRepository sessionRepository;

	private final UserAgentAnalyzer agentAnalyzer;

	public AuthService(UserRepository userRepo, PasswordEncoder passwordEncoder,
			AuthenticationTokenService tokenService, UserSessionRepository sessionRepository,
			UserAgentAnalyzer agentAnalyzer) {
		this.userRepo = userRepo;
		this.passwordEncoder = passwordEncoder;
		this.tokenService = tokenService;
		this.sessionRepository = sessionRepository;
		this.agentAnalyzer = agentAnalyzer;
	}

	public SignupResponse signup(SignupRequest signupRequest) {

		if (userRepo.existsByEmail(signupRequest.getEmail())) {
			throw new UserAlreadyExistsException("User already exist with email: " + signupRequest.getEmail());
		}

		User user = new User();
		user.setFirstName(signupRequest.getFirstName());
		user.setLastName(signupRequest.getLastName());
		user.setEmail(signupRequest.getEmail());
		user.setRole(Role.USER);
		user.setPassword(passwordEncoder.encode(signupRequest.getPassword()));
		User userResp = userRepo.save(user);

		SignupResponse response = new SignupResponse();
		response.setEmail(userResp.getEmail());
		response.setExternalId(userResp.getExternalId());
		response.setMessage("User signup successfull");

		return response;
	}

	public AuthResponse login(LoginRequest loginRequest, HttpServletRequest request) {
		AuthResponse response = new AuthResponse();
		User user = userRepo.findByEmail(loginRequest.getEmail())
				.orElseThrow(() -> new InvalidCredentialsException("Invalid email or password."));

		if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
			throw new InvalidCredentialsException("Invalid email or password.");
		}
		UserSession session = new UserSession();
		String accessToken = tokenService.generateAccessToken();
		String refreshToken = tokenService.generateRefreshToken();
		buildUserSession(request, user, session, accessToken, refreshToken);

		response.setAccessToken(accessToken);
		response.setRefreshToken(refreshToken);
		response.setEmail(user.getEmail());
		response.setExternalId(user.getExternalId());
		response.setFirstName(user.getFirstName());
		response.setTokenType(BEARER);
		return response;
	}

	private void buildUserSession(HttpServletRequest request, User user, UserSession session, String accessToken,
			String refreshToken) {
		String accessTokenHash = tokenService.hashToken(accessToken);
		String refreshTokenHash = tokenService.hashToken(refreshToken);
		session.setUser(user);
		session.setAccessToken(accessTokenHash);
		session.setRefreshToken(refreshTokenHash);

		String ipAddress = request.getRemoteAddr();
		session.setIpAddress(ipAddress);

		String userAgentData = request.getHeader("User-Agent");
		UserAgent userAgent = agentAnalyzer.parse(userAgentData);

		String browser = userAgent.getValue("AgentName");
		session.setBrowser(browser);

		String deviceType = userAgent.getValue("DeviceClass");
		session.setDeviceType(deviceType);

		String os = userAgent.getValue("OperatingSystemName");
		session.setOperatingSystem(os);

		Instant now = Instant.now();
		session.setAccessTokenExpiresAt(now.plus(Duration.ofMinutes(30)));
		session.setRefreshTokenExpiresAt(now.plus(Duration.ofDays(30)));
		session.setLastUsedAt(now);
		session.setRevoked(false);
		sessionRepository.save(session);
	}

}
