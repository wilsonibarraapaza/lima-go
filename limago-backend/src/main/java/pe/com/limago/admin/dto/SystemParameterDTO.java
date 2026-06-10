package pe.com.limago.admin.dto;

import java.time.LocalDateTime;

public record SystemParameterDTO(
        Long id,
        String paramKey,
        String paramValue,
        String description,
        String module,
        LocalDateTime updatedAt
) {}
