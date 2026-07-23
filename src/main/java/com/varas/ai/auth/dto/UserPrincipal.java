package com.varas.ai.auth.dto;

import java.util.UUID;

import com.varas.ai.user.Role;

public class UserPrincipal {

	private Long id;

    private UUID externalId;

    private Long sessionId;

    private String email;

    private String firstName;

    private String lastName;

    private Role role;

	public UserPrincipal(Long id, UUID externalId, Long sessionId, String email, String firstName, String lastName,
			Role role) {
		this.id = id;
		this.externalId = externalId;
		this.sessionId = sessionId;
		this.email = email;
		this.firstName = firstName;
		this.lastName = lastName;
		this.role = role;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public UUID getExternalId() {
		return externalId;
	}

	public void setExternalId(UUID externalId) {
		this.externalId = externalId;
	}

	public Long getSessionId() {
		return sessionId;
	}

	public void setSessionId(Long sessionId) {
		this.sessionId = sessionId;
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

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}
	
}
