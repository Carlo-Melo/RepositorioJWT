package com.carlos.kira_marketplace_backend.dto.request;

import com.carlos.kira_marketplace_backend.enums.AccountType;
import com.carlos.kira_marketplace_backend.enums.DocumentType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequestDTO(
        @NotNull(message = "O tipo de conta é obrigatório")
        AccountType accountType,

        @NotBlank(message = "O nome é obrigatório")
        String name,

        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "E-mail inválido")
        String email,

        @NotBlank(message = "A senha é obrigatória")
        @Size(min = 8, message = "A senha deve ter no mínimo 8 caracteres")
        String password,

        @NotBlank(message = "O CPF é obrigatório")
        String cpf,

        String phone,

        DocumentType documentType,
        String documentNumber,
        String bio,
        String city,
        String address,
        Double latitude,
        Double longitude
) {
}
