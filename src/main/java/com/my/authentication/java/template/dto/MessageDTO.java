package com.my.authentication.java.template.dto;

import java.time.Instant;

public record MessageDTO(
        String message,
        Instant timestamp
) {
    public MessageDTO(String message) {
        this(message, Instant.now());
    }
}
