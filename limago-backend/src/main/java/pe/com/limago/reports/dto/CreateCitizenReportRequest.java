package pe.com.limago.reports.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CreateCitizenReportRequest(
        @NotBlank(message = "El tipo de reporte es obligatorio")
        String reportType,
        
        @NotBlank(message = "La descripción es obligatoria")
        String description,
        
        @NotNull(message = "La latitud es obligatoria")
        BigDecimal latitude,
        
        @NotNull(message = "La longitud es obligatoria")
        BigDecimal longitude,
        
        Long routeId,
        Long stopId
) {}
