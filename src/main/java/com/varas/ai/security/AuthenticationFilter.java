package com.varas.ai.security;

import java.io.IOException;
import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.Optional;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.varas.ai.auth.AuthenticationTokenService;
import com.varas.ai.auth.UserSession;
import com.varas.ai.auth.UserSessionRepository;
import com.varas.ai.auth.dto.UserPrincipal;
import com.varas.ai.user.User;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class AuthenticationFilter extends OncePerRequestFilter {

	private final AuthenticationTokenService authenticationTokenService;

	private final UserSessionRepository sessionRepo;

	public AuthenticationFilter(AuthenticationTokenService authenticationTokenService,
			UserSessionRepository sessionRepo) {
		this.authenticationTokenService = authenticationTokenService;
		this.sessionRepo = sessionRepo;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		String authorizationHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

		if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
			filterChain.doFilter(request, response);
			return;
		}

		String accessToken = authorizationHeader.substring(7);

		String accessTokenHash = authenticationTokenService.hashToken(accessToken);

		Optional<UserSession> session = sessionRepo.findByAccessToken(accessTokenHash);

		if (session.isEmpty()) {
			filterChain.doFilter(request, response);
			return;
		}

		UserSession userSession = session.get();
		if (userSession.getRevoked() || Instant.now().isAfter(userSession.getAccessTokenExpiresAt())) {
			filterChain.doFilter(request, response);
			return;
		}
		User user = userSession.getUser();
		UserPrincipal principal = new UserPrincipal(user.getId(), user.getExternalId(), userSession.getId(),
				user.getEmail(), user.getFirstName(), user.getLastName(), user.getRole());

		UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(principal,
				null, Collections.emptyList());

		SecurityContextHolder.getContext().setAuthentication(authenticationToken);

		filterChain.doFilter(request, response);

	}

}
