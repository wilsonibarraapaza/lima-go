package pe.com.limago.operations.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MlPredictionResponseDTO {
    private Integer estimatedMinutes;
    private Double distanceMeters;
    private Double confidenceScore;
    private String modelVersion;
}
