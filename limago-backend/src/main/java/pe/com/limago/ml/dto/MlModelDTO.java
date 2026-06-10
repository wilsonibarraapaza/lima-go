package pe.com.limago.ml.dto;

import java.time.LocalDateTime;

public record MlModelDTO(
        Long id,
        String modelCode,
        String name,
        String description,
        String modelType,
        String status,
        LocalDateTime createdAt
) {}
