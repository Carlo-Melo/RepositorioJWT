package com.carlos.kira_marketplace_backend.service;

import com.carlos.kira_marketplace_backend.dto.response.ProfessionalResponseDTO;
import com.carlos.kira_marketplace_backend.entity.User;
import com.carlos.kira_marketplace_backend.enums.UserRole;
import com.carlos.kira_marketplace_backend.exception.BusinessException;
import com.carlos.kira_marketplace_backend.exception.ResourceNotFoundException;
import com.carlos.kira_marketplace_backend.mapper.ProfessionalMapper;
import com.carlos.kira_marketplace_backend.repository.ProfessionalRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProfessionalService {

    private final ProfessionalRepository professionalRepository;
    private final CurrentUserService currentUserService;

    public ProfessionalService(
            ProfessionalRepository professionalRepository,
            CurrentUserService currentUserService
    ) {
        this.professionalRepository = professionalRepository;
        this.currentUserService = currentUserService;
    }

    public ProfessionalResponseDTO getMe() {
        User user = currentUserService.getCurrentUser();
        if (user.getRole() != UserRole.PROFESSIONAL) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "Perfil profissional não disponível para este usuário.");
        }
        return professionalRepository.findByUserId(user.getId())
                .map(ProfessionalMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Perfil profissional não encontrado."));
    }

    public ProfessionalResponseDTO findById(Long id) {
        return professionalRepository.findById(id)
                .map(ProfessionalMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Profissional não encontrado."));
    }
}
