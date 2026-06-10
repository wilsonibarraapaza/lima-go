package pe.com.limago.datalake.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record DataLakeFileDTO(
        UUID id,
        String zone,
        String datasetName,
        String filePath,
        String fileFormat,
        Integer recordsCount,
        LocalDateTime createdAt,
        String status
) {}
