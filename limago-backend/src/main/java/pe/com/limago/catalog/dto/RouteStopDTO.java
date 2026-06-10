package pe.com.limago.catalog.dto;

public record RouteStopDTO(
        Long id,
        Long routeId,
        StopDTO stop,
        Integer stopOrder,
        Double distanceFromOriginKm,
        String direction,
        String status
) {}
