package com.varas.ai.security;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.varas.ai.auth.AuthenticationTokenService;
import com.varas.ai.auth.UserSessionRepository;
import com.varas.ai.common.exception.CustomAuthenticationEntryPoint;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

//	private final AuthenticationFilter authenticationFilter;
//
//	public SecurityConfig(AuthenticationFilter authenticationFilter) {
//		this.authenticationFilter = authenticationFilter;
//	}
	
	@Bean
	FilterRegistrationBean<AuthenticationFilter> authenticationFilterRegistration(
			AuthenticationFilter authenticationFilter) {

		FilterRegistrationBean<AuthenticationFilter> registration = new FilterRegistrationBean<>(authenticationFilter);

		registration.setEnabled(false);

		return registration;
	}
	
	@Bean
	AuthenticationFilter authenticationFilter(AuthenticationTokenService authenticationTokenService,
			UserSessionRepository sessionRepo, AuthenticationEntryPoint authenticationEntryPoint) {

		return new AuthenticationFilter(authenticationTokenService, sessionRepo, authenticationEntryPoint);
	}

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http, AuthenticationFilter authenticationFilter,
			CustomAuthenticationEntryPoint customAuthenticationEntryPoint) throws Exception {

		http.csrf(AbstractHttpConfigurer::disable)
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.exceptionHandling(exception -> exception.authenticationEntryPoint(customAuthenticationEntryPoint))
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/api/v1/auth/signup", "/api/v1/auth/login", "/api/v1/auth/refresh", "/error")
						.permitAll().anyRequest().authenticated())
				.addFilterBefore(authenticationFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}
	
	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

}
