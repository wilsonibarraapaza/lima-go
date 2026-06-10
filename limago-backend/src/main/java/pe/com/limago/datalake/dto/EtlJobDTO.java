package pe.com.limago.datalake.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record EtlJobDTO(
        UUID id,
        String jobName,
        String sourceZone,
        String targetZone,
        String status,
        LocalDateTime startedAt,
        LocalDateTime finishedAt,
        Integer recordsIn,
        Integer recordsOut,
        String errorMessage
) {}
