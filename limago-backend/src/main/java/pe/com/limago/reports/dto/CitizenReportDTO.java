package pe.com.limago.reports.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record CitizenReportDTO(
        UUID id,
        String reportType,
        String description,
        BigDecimal latitude,
        BigDecimal longitude,
        String status,
        LocalDateTime createdAt,
        Long routeId,
        Long stopId
) {}
