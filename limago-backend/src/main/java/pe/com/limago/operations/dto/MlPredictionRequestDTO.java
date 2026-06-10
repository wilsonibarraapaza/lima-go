package pe.com.limago.operations.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MlPredictionRequestDTO {
    private Long routeId;
    private Long stopId;
    private Double vehicleLat;
    private Double vehicleLon;
    private Double stopLat;
    private Double stopLon;
    private Double currentSpeedKmh;
    private String timeOfDay;
    private String weatherConditions;
}
