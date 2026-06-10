package pe.com.limago.catalog.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import pe.com.limago.catalog.dto.ZoneDTO;
import pe.com.limago.catalog.entity.Zone;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ZoneMapper {
    @Mapping(source = "district.id", target = "districtId")
    ZoneDTO toDto(Zone entity);
    List<ZoneDTO> toDtoList(List<Zone> entities);
}
