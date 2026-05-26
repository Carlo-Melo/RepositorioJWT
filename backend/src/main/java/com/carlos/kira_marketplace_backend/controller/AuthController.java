package com.carlos.kira_marketplace_backend.controller;

import com.carlos.kira_marketplace_backend.dto.request.LoginRequestDTO;
import com.carlos.kira_marketplace_backend.dto.request.RegisterRequestDTO;
import com.carlos.kira_marketplace_backend.dto.response.AuthResponseDTO;
import com.carlos.kira_marketplace_backend.dto.response.RegisterResponseDTO;
import com.carlos.kira_marketplace_backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponseDTO register(@Valid @RequestBody RegisterRequestDTO request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponseDTO login(@Valid @RequestBody LoginRequestDTO request) {
        return authService.login(request);
    }
}
