package pe.com.limago.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CreateStopRequest(
    @NotBlank String code,
    @NotBlank String name,
    String description,
    @NotNull BigDecimal latitude,
    @NotNull BigDecimal longitude,
    String address,
    String stopType
) {}
