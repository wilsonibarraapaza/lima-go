package pe.com.limago.security.dto;

public record AuthResponse(
    String token,
    String tokenType,
    Long expiresInMinutes,
    UserSummary user
) {}
