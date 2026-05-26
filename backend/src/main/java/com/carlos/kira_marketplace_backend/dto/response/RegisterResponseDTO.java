package com.carlos.kira_marketplace_backend.dto.response;

public record RegisterResponseDTO(
        UserResponseDTO user,
        ProfessionalResponseDTO professional
) {
}
