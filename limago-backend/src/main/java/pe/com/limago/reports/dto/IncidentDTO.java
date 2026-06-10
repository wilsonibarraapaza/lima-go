package pe.com.limago.reports.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record IncidentDTO(
        UUID id,
        String incidentType,
        String title,
        String description,
        String severity,
        BigDecimal latitude,
        BigDecimal longitude,
        String status,
        LocalDateTime startedAt,
        Long routeId,
        Long stopId
) {}
