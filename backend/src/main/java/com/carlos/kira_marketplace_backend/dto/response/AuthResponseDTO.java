package com.carlos.kira_marketplace_backend.dto.response;

public record AuthResponseDTO(
        String tokenType,
        String accessToken,
        long expiresInMs,
        UserResponseDTO user,
        ProfessionalResponseDTO professional
) {
}
