package pe.com.limago.reports.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CreateIncidentRequest(
        @NotBlank(message = "El tipo de incidente es obligatorio")
        String incidentType,
        
        @NotBlank(message = "El título es obligatorio")
        String title,
        
        String description,
        
        @NotBlank(message = "La severidad es obligatoria")
        String severity,
        
        @NotNull(message = "La latitud es obligatoria")
        BigDecimal latitude,
        
        @NotNull(message = "La longitud es obligatoria")
        BigDecimal longitude,
        
        Long routeId,
        Long stopId
) {}
