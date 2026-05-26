package com.carlos.kira_marketplace_backend.dto.response;

import com.carlos.kira_marketplace_backend.enums.UserRole;

import java.time.LocalDateTime;

public record UserResponseDTO(
        Long id,
        String name,
        String email,
        String cpf,
        String phone,
        UserRole role,
        LocalDateTime createdAt
) {
}
