package com.my.authentication.java.template.dto;

public record ResetPasswordDTO(
        @NotBlank(message = "Token é obrigatório")
        String token,

        @NotBlank(message = "Nova senha é obrigatória")
        @StrongPassword
        String newPassword
) {}
