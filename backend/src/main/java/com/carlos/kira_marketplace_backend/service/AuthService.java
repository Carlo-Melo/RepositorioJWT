package com.carlos.kira_marketplace_backend.service;

import com.carlos.kira_marketplace_backend.dto.request.LoginRequestDTO;
import com.carlos.kira_marketplace_backend.dto.request.RegisterRequestDTO;
import com.carlos.kira_marketplace_backend.dto.response.AuthResponseDTO;
import com.carlos.kira_marketplace_backend.dto.response.ProfessionalResponseDTO;
import com.carlos.kira_marketplace_backend.dto.response.RegisterResponseDTO;
import com.carlos.kira_marketplace_backend.entity.Professional;
import com.carlos.kira_marketplace_backend.entity.User;
import com.carlos.kira_marketplace_backend.enums.AccountType;
import com.carlos.kira_marketplace_backend.enums.UserRole;
import com.carlos.kira_marketplace_backend.exception.BusinessException;
import com.carlos.kira_marketplace_backend.mapper.ProfessionalMapper;
import com.carlos.kira_marketplace_backend.mapper.UserMapper;
import com.carlos.kira_marketplace_backend.repository.ProfessionalRepository;
import com.carlos.kira_marketplace_backend.repository.UserRepository;
import com.carlos.kira_marketplace_backend.security.jwt.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final ProfessionalRepository professionalRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public AuthService(
            UserRepository userRepository,
            ProfessionalRepository professionalRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtUtil jwtUtil
    ) {
        this.userRepository = userRepository;
        this.professionalRepository = professionalRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    public RegisterResponseDTO register(RegisterRequestDTO request) {
        validateRegisterRequest(request);

        String email = request.email().trim().toLowerCase();
        String normalizedCpf = normalizeCpf(request.cpf());

        if (userRepository.existsByEmail(email)) {
            throw new BusinessException(HttpStatus.CONFLICT, "E-mail já cadastrado.");
        }
        if (userRepository.existsByCpf(normalizedCpf)) {
            throw new BusinessException(HttpStatus.CONFLICT, "CPF já cadastrado.");
        }

        UserRole role = mapAccountTypeToRole(request.accountType());

        User user = User.builder()
                .name(request.name().trim())
                .email(email)
                .password(passwordEncoder.encode(request.password()))
                .cpf(normalizedCpf)
                .phone(request.phone())
                .role(role)
                .build();

        user = userRepository.save(user);

        Professional professional = null;
        if (request.accountType() == AccountType.PROFESSIONAL) {
            professional = createProfessional(request, user);
        }

        return new RegisterResponseDTO(
                UserMapper.toResponse(user),
                professional != null ? ProfessionalMapper.toResponse(professional) : null
        );
    }

    public AuthResponseDTO login(LoginRequestDTO request) {
        String email = request.email().trim().toLowerCase();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password())
        );

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas."));

        String token = jwtUtil.generateToken(user);

        ProfessionalResponseDTO professionalDto = professionalRepository.findByUserId(user.getId())
                .map(ProfessionalMapper::toResponse)
                .orElse(null);

        return new AuthResponseDTO(
                "Bearer",
                token,
                jwtUtil.getExpirationMs(),
                UserMapper.toResponse(user),
                professionalDto
        );
    }

    private Professional createProfessional(RegisterRequestDTO request, User user) {
        String documentNumber = request.documentNumber().trim();

        if (professionalRepository.existsByDocumentNumber(documentNumber)) {
            throw new BusinessException(HttpStatus.CONFLICT, "Documento profissional já cadastrado.");
        }

        Professional professional = Professional.builder()
                .user(user)
                .documentType(request.documentType())
                .documentNumber(documentNumber)
                .bio(request.bio())
                .city(request.city())
                .address(request.address())
                .latitude(request.latitude())
                .longitude(request.longitude())
                .build();

        return professionalRepository.save(professional);
    }

    private void validateRegisterRequest(RegisterRequestDTO request) {
        if (request.accountType() == AccountType.PROFESSIONAL) {
            if (request.documentType() == null) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "Tipo de documento é obrigatório para profissionais.");
            }
            if (!StringUtils.hasText(request.documentNumber())) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "Número do documento é obrigatório para profissionais.");
            }
        }
    }

    private UserRole mapAccountTypeToRole(AccountType accountType) {
        return switch (accountType) {
            case CLIENT -> UserRole.CLIENT;
            case PROFESSIONAL -> UserRole.PROFESSIONAL;
        };
    }

    private String normalizeCpf(String cpf) {
        return cpf.replaceAll("\\D", "");
    }
}
