package com.carlos.kira_marketplace_backend.mapper;

import com.carlos.kira_marketplace_backend.dto.response.ProfessionalResponseDTO;
import com.carlos.kira_marketplace_backend.entity.Professional;

public final class ProfessionalMapper {

    private ProfessionalMapper() {
    }

    public static ProfessionalResponseDTO toResponse(Professional professional) {
        return new ProfessionalResponseDTO(
                professional.getId(),
                professional.getUser().getId(),
                professional.getDocumentType(),
                professional.getDocumentNumber(),
                professional.getBio(),
                professional.getCity(),
                professional.getAddress(),
                professional.getLatitude(),
                professional.getLongitude(),
                professional.getRating(),
                professional.getTotalReviews(),
                professional.getCreatedAt()
        );
    }
}
