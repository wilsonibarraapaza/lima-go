package pe.com.limago.operations.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record RouteStatusDTO(
    Long id,
    Long routeId,
    String routeCode,
    String status,
    String congestionLevel,
    String occupancyLevel,
    Integer currentEtaMinutes,
    Integer activeVehiclesCount,
    UUID lastEventId,
    LocalDateTime updatedAt
) {}
