package com.varas.ai.config;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.varas.ai.auth.dto.IngestionProperties;

@Configuration
public class IngestionExecutorConfig {

	@Bean(destroyMethod = "shutdown")
	public ExecutorService ingestionExecutor(IngestionProperties properties) {

		return Executors.newFixedThreadPool(properties.parallelism());
	}
}
