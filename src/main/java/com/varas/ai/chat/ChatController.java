package com.varas.ai.chat;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.varas.ai.auth.dto.UserPrincipal;

@RestController
@RequestMapping("api/v1/chat")
public class ChatController {

	@GetMapping("/me")
	public String me(@AuthenticationPrincipal UserPrincipal principal) {
	    return principal.getEmail();
	}
	
}
