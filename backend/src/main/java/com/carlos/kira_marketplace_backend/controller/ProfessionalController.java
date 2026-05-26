package com.carlos.kira_marketplace_backend.controller;

import com.carlos.kira_marketplace_backend.dto.response.ProfessionalResponseDTO;
import com.carlos.kira_marketplace_backend.service.ProfessionalService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/professionals")
public class ProfessionalController {

    private final ProfessionalService professionalService;

    public ProfessionalController(ProfessionalService professionalService) {
        this.professionalService = professionalService;
    }

    @GetMapping("/me")
    public ProfessionalResponseDTO getMe() {
        return professionalService.getMe();
    }

    @GetMapping("/{id}")
    public ProfessionalResponseDTO findById(@PathVariable Long id) {
        return professionalService.findById(id);
    }
}
