package pe.com.limago.security.dto;

import java.util.UUID;

public record UserSummary(
    UUID id,
    String firstName,
    String lastName,
    String email,
    String userType
) {}
