package pe.com.limago.catalog.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import pe.com.limago.catalog.dto.RouteStopDTO;
import pe.com.limago.catalog.entity.RouteStop;

import java.util.List;

@Mapper(componentModel = "spring", uses = {StopMapper.class})
public interface RouteStopMapper {
    @Mapping(source = "route.id", target = "routeId")
    RouteStopDTO toDto(RouteStop entity);
    List<RouteStopDTO> toDtoList(List<RouteStop> entities);
}
