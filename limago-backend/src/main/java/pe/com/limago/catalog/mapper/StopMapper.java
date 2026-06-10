package pe.com.limago.catalog.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import pe.com.limago.catalog.dto.CreateStopRequest;
import pe.com.limago.catalog.dto.StopDTO;
import pe.com.limago.catalog.entity.Stop;

import java.util.List;

@Mapper(componentModel = "spring")
public interface StopMapper {

    StopDTO toDto(Stop entity);

    List<StopDTO> toDtoList(List<Stop> entities);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "geom", ignore = true)
    @Mapping(target = "district", ignore = true)
    @Mapping(target = "zone", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Stop toEntity(CreateStopRequest request);
}
