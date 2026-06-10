package pe.com.limago.reports.dto;

import java.time.LocalDateTime;

public record AlertDTO(
    java.util.UUID id,
    String alertType,
    String severity,
    String title,
    String message,
    Long routeId,
    String routeCode,
    LocalDateTime validFrom,
    LocalDateTime validUntil,
    String status,
    LocalDateTime createdAt
) {}
