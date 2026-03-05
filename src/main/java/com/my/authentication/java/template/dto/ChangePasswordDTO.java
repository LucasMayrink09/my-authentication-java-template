package com.my.authentication.java.template.dto;

import com.my.authentication.java.template.security.StrongPassword;
import jakarta.validation.constraints.NotBlank;

public record ChangePasswordDTO(
        @NotBlank(message = "Senha atual é obrigatória")
        String currentPassword,

        @NotBlank(message = "Nova senha é obrigatória")
        @StrongPassword
        String newPassword
) {}