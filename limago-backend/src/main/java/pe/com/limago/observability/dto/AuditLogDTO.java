package pe.com.limago.observability.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record AuditLogDTO(
        UUID id,
        String action,
        String entityName,
        String entityId,
        String oldValue,
        String newValue,
        String ipAddress,
        LocalDateTime createdAt
) {}
