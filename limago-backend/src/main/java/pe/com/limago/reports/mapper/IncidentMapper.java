package pe.com.limago.reports.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import pe.com.limago.reports.dto.CreateIncidentRequest;
import pe.com.limago.reports.dto.IncidentDTO;
import pe.com.limago.reports.entity.Incident;

import java.util.List;

@Mapper(componentModel = "spring")
public interface IncidentMapper {

    @Mapping(source = "route.id", target = "routeId")
    @Mapping(source = "stop.id", target = "stopId")
    IncidentDTO toDto(Incident entity);

    List<IncidentDTO> toDtoList(List<Incident> entities);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "district", ignore = true)
    @Mapping(target = "zone", ignore = true)
    @Mapping(target = "route", ignore = true)
    @Mapping(target = "stop", ignore = true)
    @Mapping(target = "geom", ignore = true)
    @Mapping(target = "affectedAreaGeom", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "startedAt", ignore = true)
    @Mapping(target = "endedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Incident toEntity(CreateIncidentRequest request);
}
