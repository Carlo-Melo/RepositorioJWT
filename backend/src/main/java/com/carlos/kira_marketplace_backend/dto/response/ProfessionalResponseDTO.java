package com.carlos.kira_marketplace_backend.dto.response;

import com.carlos.kira_marketplace_backend.enums.DocumentType;

import java.time.LocalDateTime;

public record ProfessionalResponseDTO(
        Long id,
        Long userId,
        DocumentType documentType,
        String documentNumber,
        String bio,
        String city,
        String address,
        Double latitude,
        Double longitude,
        Double rating,
        Integer totalReviews,
        LocalDateTime createdAt
) {
}
