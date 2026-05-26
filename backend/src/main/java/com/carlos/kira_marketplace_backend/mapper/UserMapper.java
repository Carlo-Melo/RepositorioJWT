package com.carlos.kira_marketplace_backend.mapper;

import com.carlos.kira_marketplace_backend.dto.response.UserResponseDTO;
import com.carlos.kira_marketplace_backend.entity.User;

public final class UserMapper {

    private UserMapper() {
    }

    public static UserResponseDTO toResponse(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getCpf(),
                user.getPhone(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}
