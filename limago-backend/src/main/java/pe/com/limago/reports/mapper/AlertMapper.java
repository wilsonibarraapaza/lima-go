package pe.com.limago.reports.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import pe.com.limago.reports.dto.AlertDTO;
import pe.com.limago.reports.entity.Alert;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AlertMapper {

    @Mapping(target = "routeId", source = "route.id")
    @Mapping(target = "routeCode", source = "route.code")
    AlertDTO toDto(Alert entity);

    List<AlertDTO> toDtoList(List<Alert> entities);
}
