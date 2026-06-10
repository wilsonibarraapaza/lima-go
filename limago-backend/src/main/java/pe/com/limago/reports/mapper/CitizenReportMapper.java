package pe.com.limago.reports.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import pe.com.limago.reports.dto.CitizenReportDTO;
import pe.com.limago.reports.dto.CreateCitizenReportRequest;
import pe.com.limago.reports.entity.CitizenReport;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CitizenReportMapper {

    @Mapping(source = "route.id", target = "routeId")
    @Mapping(source = "stop.id", target = "stopId")
    CitizenReportDTO toDto(CitizenReport entity);

    List<CitizenReportDTO> toDtoList(List<CitizenReport> entities);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "channelId", ignore = true)
    @Mapping(target = "geom", ignore = true)
    @Mapping(target = "district", ignore = true)
    @Mapping(target = "zone", ignore = true)
    @Mapping(target = "route", ignore = true)
    @Mapping(target = "stop", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "validatedBy", ignore = true)
    @Mapping(target = "validatedAt", ignore = true)
    CitizenReport toEntity(CreateCitizenReportRequest request);
}
