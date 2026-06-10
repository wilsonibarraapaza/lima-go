package pe.com.limago.catalog.mapper;

import org.mapstruct.Mapper;
import pe.com.limago.catalog.dto.DistrictDTO;
import pe.com.limago.catalog.entity.District;

import java.util.List;

@Mapper(componentModel = "spring")
public interface DistrictMapper {
    DistrictDTO toDto(District entity);
    List<DistrictDTO> toDtoList(List<District> entities);
}
