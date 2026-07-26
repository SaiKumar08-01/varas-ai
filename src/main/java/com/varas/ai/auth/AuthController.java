package com.varas.ai.auth;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.varas.ai.auth.dto.AuthResponse;
import com.varas.ai.auth.dto.LoginRequest;
import com.varas.ai.auth.dto.LogoutResponse;
import com.varas.ai.auth.dto.RefreshTokenRequest;
import com.varas.ai.auth.dto.RefreshTokenResponse;
import com.varas.ai.auth.dto.SignupRequest;
import com.varas.ai.auth.dto.SignupResponse;
import com.varas.ai.auth.dto.UserPrincipal;
import com.varas.ai.auth.dto.UserPrincipalResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping(value = "api/v1/auth")
public class AuthController {

	private final AuthService authService;

	AuthController(AuthService authService) {
		this.authService = authService;
	}

	@PostMapping("/signup")
	public ResponseEntity<SignupResponse> signup(@Valid @RequestBody SignupRequest signupRequest) {
		return ResponseEntity.status(HttpStatus.CREATED).body(authService.signup(signupRequest));
	}

	@PostMapping("/login")
	public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest loginRequest,
			HttpServletRequest request) {
		return ResponseEntity.ok(authService.login(loginRequest, request));
	}

	@PostMapping("/refresh")
	public ResponseEntity<RefreshTokenResponse> refreshAccessToken(
			@Valid @RequestBody RefreshTokenRequest refreshTokenRequest) {
		return ResponseEntity.ok(authService.refresh(refreshTokenRequest));
	}

	@PostMapping("/logout")
	public ResponseEntity<LogoutResponse> logout() {
		return ResponseEntity.ok(authService.logout());
	}

	@GetMapping("/me")
	public ResponseEntity<UserPrincipalResponse> me(@AuthenticationPrincipal UserPrincipal principal) {
		return ResponseEntity.ok(new UserPrincipalResponse(principal.getFirstName(), principal.getLastName(),
				principal.getEmail(), principal.getRole().name()));
	}

}
