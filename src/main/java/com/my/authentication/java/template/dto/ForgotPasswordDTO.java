package com.my.authentication.java.template.dto;

public record ForgotPasswordDTO(
        @NotBlank(message = "Email é obrigatório")
        @Email(message = "Email inválido")
        String email
) {}
