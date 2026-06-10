package pe.com.limago.operations.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record GpsLocationRequest(
    @NotNull Long vehicleId,
    Long routeId,
    @NotNull BigDecimal latitude,
    @NotNull BigDecimal longitude,
    BigDecimal speedKmh,
    BigDecimal heading,
    String occupancyLevel,
    @NotNull LocalDateTime recordedAt
) {}
