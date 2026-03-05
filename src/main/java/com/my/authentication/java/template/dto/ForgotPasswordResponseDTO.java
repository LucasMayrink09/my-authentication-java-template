package com.my.authentication.java.template.dto;

public record ForgotPasswordResponseDTO(
        String message,
        String resetCode
) {}
