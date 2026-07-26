package com.varas.ai.chat.service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.varas.ai.chat.Provider;

@Service
public class AiProviderFactory {

	private final Map<Provider, AiProviderService> providers;

	public AiProviderFactory(List<AiProviderService> services) {
		this.providers = services.stream()
				.collect(Collectors.toMap(AiProviderService::getProvider, Function.identity()));
	}

	public AiProviderService getProvider(Provider provider) {
		AiProviderService service = providers.get(provider);

		if (service == null) {
			throw new IllegalArgumentException("Unsupported provider: " + provider);
		}

		return service;
	}
}
