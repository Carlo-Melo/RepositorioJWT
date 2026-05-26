package com.carlos.kira_marketplace_backend.service;

import com.carlos.kira_marketplace_backend.dto.request.RegisterRequestDTO;
import com.carlos.kira_marketplace_backend.dto.response.RegisterResponseDTO;
import com.carlos.kira_marketplace_backend.enums.AccountType;
import com.carlos.kira_marketplace_backend.enums.DocumentType;
import com.carlos.kira_marketplace_backend.enums.UserRole;
import com.carlos.kira_marketplace_backend.exception.BusinessException;
import com.carlos.kira_marketplace_backend.repository.ProfessionalRepository;
import com.carlos.kira_marketplace_backend.repository.UserRepository;
import com.carlos.kira_marketplace_backend.security.jwt.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private ProfessionalRepository professionalRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerClient_shouldNotCreateProfessional() {
        RegisterRequestDTO request = new RegisterRequestDTO(
                AccountType.CLIENT,
                "Maria",
                "maria@email.com",
                "senha12345",
                "123.456.789-00",
                "11999999999",
                null, null, null, null, null, null, null
        );

        when(userRepository.existsByEmail("maria@email.com")).thenReturn(false);
        when(userRepository.existsByCpf("12345678900")).thenReturn(false);
        when(passwordEncoder.encode("senha12345")).thenReturn("hash");
        when(userRepository.save(any())).thenAnswer(invocation -> {
            var user = invocation.getArgument(0, com.carlos.kira_marketplace_backend.entity.User.class);
            user.setId(1L);
            return user;
        });

        RegisterResponseDTO response = authService.register(request);

        assertEquals(UserRole.CLIENT, response.user().role());
        assertNull(response.professional());
        verify(professionalRepository, never()).save(any());
    }

    @Test
    void registerProfessional_withoutDocument_shouldFail() {
        RegisterRequestDTO request = new RegisterRequestDTO(
                AccountType.PROFESSIONAL,
                "João",
                "joao@email.com",
                "senha12345",
                "987.654.321-00",
                null,
                null, null, null, null, null, null, null
        );

        assertThrows(BusinessException.class, () -> authService.register(request));
    }

    @Test
    void registerProfessional_withDocument_shouldCreateProfile() {
        RegisterRequestDTO request = new RegisterRequestDTO(
                AccountType.PROFESSIONAL,
                "João",
                "joao@email.com",
                "senha12345",
                "987.654.321-00",
                null,
                DocumentType.CRM,
                "CRM12345",
                "Bio",
                "São Paulo",
                null, null, null
        );

        when(userRepository.existsByEmail("joao@email.com")).thenReturn(false);
        when(userRepository.existsByCpf("98765432100")).thenReturn(false);
        when(professionalRepository.existsByDocumentNumber("CRM12345")).thenReturn(false);
        when(passwordEncoder.encode("senha12345")).thenReturn("hash");
        when(userRepository.save(any())).thenAnswer(invocation -> {
            var user = invocation.getArgument(0, com.carlos.kira_marketplace_backend.entity.User.class);
            user.setId(2L);
            return user;
        });
        when(professionalRepository.save(any())).thenAnswer(invocation -> {
            var professional = invocation.getArgument(0, com.carlos.kira_marketplace_backend.entity.Professional.class);
            professional.setId(10L);
            return professional;
        });

        RegisterResponseDTO response = authService.register(request);

        assertEquals(UserRole.PROFESSIONAL, response.user().role());
        assertNotNull(response.professional());
        assertEquals("CRM12345", response.professional().documentNumber());
    }
}
