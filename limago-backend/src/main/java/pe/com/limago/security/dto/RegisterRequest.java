package pe.com.limago.security.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RegisterRequest(
    String documentType,
    String documentNumber,
    @NotBlank String firstName,
    String lastName,
    @Email String email,
    String phone,
    @NotBlank String password,
    String userType
) {}
