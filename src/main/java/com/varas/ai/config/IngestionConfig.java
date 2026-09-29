package com.varas.ai.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import com.varas.ai.auth.dto.IngestionProperties;

@Configuration
@EnableConfigurationProperties(IngestionProperties.class)
public class IngestionConfig {

}
