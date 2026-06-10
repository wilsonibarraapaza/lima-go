package pe.com.limago.common.dto;

public record ErrorResponse(
    String code,
    String message,
    String path,
    String timestamp
) {}
