package com.varas.ai.chat.dto;

import java.util.List;

public record ParsedDocument(String fileName, String contentType, List<ParsedPage> pages) {

}
