package com.varas.ai.auth;

import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.varas.ai.auth.dto.AuthResponse;
import com.varas.ai.auth.dto.SignupRequest;
import com.varas.ai.auth.dto.SignupResponse;
import com.varas.ai.common.exception.UserAlreadyExistsException;
import com.varas.ai.user.Role;
import com.varas.ai.user.User;
import com.varas.ai.user.UserRepository;

@Service
public class AuthService {

	private final UserRepository userRepo;
	
	private final PasswordEncoder passwordEncoder;

	public AuthService(UserRepository userRepo, PasswordEncoder passwordEncoder) {
		this.userRepo = userRepo;
		this.passwordEncoder = passwordEncoder;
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
	
}
