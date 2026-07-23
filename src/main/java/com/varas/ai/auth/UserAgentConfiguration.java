package com.varas.ai.auth;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import nl.basjes.parse.useragent.UserAgentAnalyzer;

@Configuration
public class UserAgentConfiguration {

	@Bean
	UserAgentAnalyzer userAgentAnalyzer() {
		return UserAgentAnalyzer.newBuilder().hideMatcherLoadStats().withCache(1000).build();
	}
}
