package com.varas.ai.auth;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserSessionRepository extends JpaRepository<UserSession, Long> {

//	@Query("""
//		    SELECT us
//		    FROM UserSession us
//		    JOIN FETCH us.user
//		    WHERE us.accessToken = :accessToken
//		""")
	@EntityGraph(attributePaths = "user")
	Optional<UserSession> findByAccessToken(String accessToken);
	
	Optional<UserSession> findByRefreshToken(String refreshToken);
	
}
