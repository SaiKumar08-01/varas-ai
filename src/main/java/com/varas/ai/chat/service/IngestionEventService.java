package com.varas.ai.chat.service;

import org.springframework.stereotype.Component;

import com.varas.ai.chat.dto.IngestionProgressEvent;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

@Component
public class IngestionEventService {

	private final Sinks.Many<IngestionProgressEvent> sink = Sinks.many().multicast().onBackpressureBuffer();
	
	public void publish(IngestionProgressEvent event) {
		sink.tryEmitNext(event);
	}
	
	public Flux<IngestionProgressEvent> stream() {
		return sink.asFlux();
	}
	
}
