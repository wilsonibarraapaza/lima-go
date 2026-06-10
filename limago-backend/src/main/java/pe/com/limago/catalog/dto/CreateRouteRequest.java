package pe.com.limago.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CreateRouteRequest(
    @NotBlank String code,
    @NotBlank String name,
    String originName,
    String destinationName,
    @NotNull BigDecimal originLatitude,
    @NotNull BigDecimal originLongitude,
    @NotNull BigDecimal destinationLatitude,
    @NotNull BigDecimal destinationLongitude,
    String routeType,
    BigDecimal estimatedDistanceKm,
    Integer baseEtaMinutes
) {}
