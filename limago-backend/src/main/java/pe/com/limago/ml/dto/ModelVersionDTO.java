package pe.com.limago.ml.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record ModelVersionDTO(
        UUID id,
        Long modelId,
        String version,
        String hyperparameters,
        String metrics,
        String artifactPath,
        String status,
        LocalDateTime createdAt
) {}
