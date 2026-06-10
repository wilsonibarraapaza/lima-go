package pe.com.limago.catalog.dto;

import java.math.BigDecimal;

public record StopDTO(
    Long id,
    String code,
    String name,
    String description,
    BigDecimal latitude,
    BigDecimal longitude,
    String address,
    String stopType,
    String status
) {}
