package pe.com.limago.catalog.dto;

import java.math.BigDecimal;

public record RouteDTO(
    Long id,
    String code,
    String name,
    String originName,
    String destinationName,
    BigDecimal originLatitude,
    BigDecimal originLongitude,
    BigDecimal destinationLatitude,
    BigDecimal destinationLongitude,
    String routeType,
    BigDecimal estimatedDistanceKm,
    Integer baseEtaMinutes,
    String status
) {}
