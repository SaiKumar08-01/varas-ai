package com.varas.ai.chat.controller;

import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.varas.ai.chat.dto.IngestionProgressEvent;
import com.varas.ai.chat.service.IngestionEventService;

import reactor.core.publisher.Flux;

@RestController
@RequestMapping("api/v1/ingestion")
public class IngestionController {

	private final IngestionEventService eventService;

	public IngestionController(IngestionEventService eventService) {
		this.eventService = eventService;
	}

	@GetMapping(value = "/events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
	public Flux<ServerSentEvent<IngestionProgressEvent>> events() {
		return eventService.stream()
				.map(event -> ServerSentEvent.<IngestionProgressEvent>builder().event("progress").data(event).build());
	}

}
