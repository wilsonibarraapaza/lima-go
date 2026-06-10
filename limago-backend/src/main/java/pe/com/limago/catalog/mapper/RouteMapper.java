package pe.com.limago.catalog.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import pe.com.limago.catalog.dto.CreateRouteRequest;
import pe.com.limago.catalog.dto.RouteDTO;
import pe.com.limago.catalog.entity.Route;

import java.util.List;

@Mapper(componentModel = "spring")
public interface RouteMapper {

    RouteDTO toDto(Route entity);

    List<RouteDTO> toDtoList(List<Route> entities);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "operator", ignore = true)
    @Mapping(target = "originGeom", ignore = true)
    @Mapping(target = "destinationGeom", ignore = true)
    @Mapping(target = "routeGeom", ignore = true)
    @Mapping(target = "routeGeojson", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Route toEntity(CreateRouteRequest request);
}
