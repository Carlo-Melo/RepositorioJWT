package com.carlos.kira_marketplace_backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UserUpdateRequestDTO(
        String name,
        @Email(message = "E-mail inválido")
        String email,
        @Size(min = 8, message = "A senha deve ter no mínimo 8 caracteres")
        String password,
        String phone
) {
}
