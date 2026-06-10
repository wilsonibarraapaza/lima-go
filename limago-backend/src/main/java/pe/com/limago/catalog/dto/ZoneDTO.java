package pe.com.limago.catalog.dto;

public record ZoneDTO(
        Long id,
        String code,
        String name,
        String zoneType,
        Long districtId,
        String status
) {}
