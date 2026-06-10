package pe.com.limago.operations.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EtaResponseDTO {
    private Long routeId;
    private Long stopId;
    private String vehiclePlate;
    private Integer estimatedMinutes;
    private Double distanceMeters;
}
