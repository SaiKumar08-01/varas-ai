package com.varas.ai.auth.dto;

import java.time.Instant;

public record ApiErrorResponse(int statusCode, String message, Instant timestamp) {

}
