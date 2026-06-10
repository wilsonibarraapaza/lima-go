package pe.com.limago.catalog.dto;

public record DistrictDTO(
        Long id,
        String ubigeo,
        String name,
        String province,
        String region,
        String status
) {}
