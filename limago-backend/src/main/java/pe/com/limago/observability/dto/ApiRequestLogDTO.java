package pe.com.limago.observability.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record ApiRequestLogDTO(
        UUID id,
        String method,
        String path,
        Integer statusCode,
        Integer latencyMs,
        String ipAddress,
        LocalDateTime createdAt
) {}
