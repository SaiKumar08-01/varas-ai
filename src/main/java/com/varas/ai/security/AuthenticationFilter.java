package com.varas.ai.security;

import java.io.IOException;
import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.Optional;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.varas.ai.auth.AuthenticationTokenService;
import com.varas.ai.auth.UserSession;
import com.varas.ai.auth.UserSessionRepository;
import com.varas.ai.auth.dto.UserPrincipal;
import com.varas.ai.common.exception.InvalidAccessTokenException;
import com.varas.ai.user.User;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class AuthenticationFilter extends OncePerRequestFilter {

	private final AuthenticationTokenService authenticationTokenService;

	private final UserSessionRepository sessionRepo;

	private final AuthenticationEntryPoint authenticationEntryPoint;

	public AuthenticationFilter(AuthenticationTokenService authenticationTokenService,
			UserSessionRepository sessionRepo, AuthenticationEntryPoint authenticationEntryPoint) {
		this.authenticationTokenService = authenticationTokenService;
		this.sessionRepo = sessionRepo;
		this.authenticationEntryPoint = authenticationEntryPoint;
	}
	
	@Override
	protected boolean shouldNotFilterAsyncDispatch() {
	    return false;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		try {
			authenticate(request);

			filterChain.doFilter(request, response);

		} catch (AuthenticationException ex) {

			SecurityContextHolder.clearContext();

			authenticationEntryPoint.commence(request, response, ex);
		}

	}

	private void authenticate(HttpServletRequest request)
			throws IOException, ServletException {
		String authorizationHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

		if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
			System.out.println("AUTH FILTER -> No bearer token");
			return;
		}

		String accessToken = authorizationHeader.substring(7);

		String accessTokenHash = authenticationTokenService.hashToken(accessToken);

		Optional<UserSession> session = sessionRepo.findByAccessToken(accessTokenHash);

		if (session.isEmpty()) {
			throw new InvalidAccessTokenException("Invalid access token");
		}

		UserSession userSession = session.get();

		if (userSession.getRevoked()) {
			throw new InvalidAccessTokenException("Access token has been revoked");
		}
		if (Instant.now().isAfter(userSession.getAccessTokenExpiresAt())) {
			throw new InvalidAccessTokenException("Access token expired");
		}
		User user = userSession.getUser();
		UserPrincipal principal = new UserPrincipal(user.getId(), user.getExternalId(), userSession.getId(),
				user.getEmail(), user.getFirstName(), user.getLastName(), user.getRole());

		UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(principal,
				null, Collections.emptyList());

		SecurityContextHolder.getContext().setAuthentication(authenticationToken);
	}

}
