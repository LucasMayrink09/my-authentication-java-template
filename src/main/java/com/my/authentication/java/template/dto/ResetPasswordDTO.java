package com.my.authentication.java.template.dto;

import jakarta.validation.constraints.NotBlank;
import com.my.authentication.java.template.security.StrongPassword;

public record ResetPasswordDTO(
        @NotBlank(message = "Token é obrigatório")
        String token,

        @NotBlank(message = "Nova senha é obrigatória")
        @StrongPassword
        String newPassword
) {}
