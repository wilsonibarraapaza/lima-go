package pe.com.limago.operations.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import pe.com.limago.operations.dto.RouteStatusDTO;
import pe.com.limago.operations.entity.RouteStatus;

@Mapper(componentModel = "spring")
public interface RouteStatusMapper {
    
    @Mapping(target = "routeId", source = "route.id")
    @Mapping(target = "routeCode", source = "route.code")
    RouteStatusDTO toDto(RouteStatus entity);
}
