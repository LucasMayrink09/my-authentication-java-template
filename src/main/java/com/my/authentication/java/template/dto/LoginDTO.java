package com.my.authentication.java.template.dto;

public record LoginDTO(
        @NotBlank(message = "Email é obrigatório")
        @Email(message = "Email inválido")
        @Size(max = 254)
        String email,

        @NotBlank(message = "Senha é obrigatória")
        @Size(max = 128)
        String password
) {}