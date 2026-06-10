package pe.com.limago.observability.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record ServiceHealthLogDTO(
        UUID id,
        String serviceName,
        String status,
        Integer latencyMs,
        String message,
        LocalDateTime checkedAt
) {}
