package com.carlos.kira_marketplace_backend.service;

import com.carlos.kira_marketplace_backend.dto.request.UserUpdateRequestDTO;
import com.carlos.kira_marketplace_backend.dto.response.UserResponseDTO;
import com.carlos.kira_marketplace_backend.entity.User;
import com.carlos.kira_marketplace_backend.exception.BusinessException;
import com.carlos.kira_marketplace_backend.exception.ResourceNotFoundException;
import com.carlos.kira_marketplace_backend.mapper.UserMapper;
import com.carlos.kira_marketplace_backend.repository.ProfessionalRepository;
import com.carlos.kira_marketplace_backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final ProfessionalRepository professionalRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserService currentUserService;

    public UserService(
            UserRepository userRepository,
            ProfessionalRepository professionalRepository,
            PasswordEncoder passwordEncoder,
            CurrentUserService currentUserService
    ) {
        this.userRepository = userRepository;
        this.professionalRepository = professionalRepository;
        this.passwordEncoder = passwordEncoder;
        this.currentUserService = currentUserService;
    }

    public UserResponseDTO getMe() {
        return UserMapper.toResponse(currentUserService.getCurrentUser());
    }

    public UserResponseDTO findById(Long id) {
        User current = currentUserService.getCurrentUser();
        ensureSelfAccess(current, id);
        return UserMapper.toResponse(getUserOrThrow(id));
    }

    @Transactional
    public UserResponseDTO update(Long id, UserUpdateRequestDTO request) {
        User current = currentUserService.getCurrentUser();
        ensureSelfAccess(current, id);

        User user = getUserOrThrow(id);

        if (StringUtils.hasText(request.name())) {
            user.setName(request.name().trim());
        }

        if (StringUtils.hasText(request.email())) {
            String email = request.email().trim().toLowerCase();
            if (!email.equals(user.getEmail()) && userRepository.existsByEmail(email)) {
                throw new BusinessException(HttpStatus.CONFLICT, "E-mail já cadastrado.");
            }
            user.setEmail(email);
        }

        if (StringUtils.hasText(request.password())) {
            user.setPassword(passwordEncoder.encode(request.password()));
        }

        if (request.phone() != null) {
            user.setPhone(request.phone());
        }

        return UserMapper.toResponse(userRepository.save(user));
    }

    @Transactional
    public void delete(Long id) {
        User current = currentUserService.getCurrentUser();
        ensureSelfAccess(current, id);

        User user = getUserOrThrow(id);
        professionalRepository.findByUserId(user.getId()).ifPresent(professionalRepository::delete);
        userRepository.delete(user);
    }

    private User getUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado."));
    }

    private void ensureSelfAccess(User current, Long targetId) {
        if (!current.getId().equals(targetId)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "Você só pode acessar sua própria conta.");
        }
    }
}
