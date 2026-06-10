package pe.com.limago.features.dto;

import java.time.LocalDateTime;

public record OnlineFeatureDTO(
    String featureKey,
    String entityType,
    String entityId,
    String featureValue,
    LocalDateTime updatedAt
) {}
