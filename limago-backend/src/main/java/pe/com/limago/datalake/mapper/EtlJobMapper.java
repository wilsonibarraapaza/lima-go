package pe.com.limago.datalake.mapper;

import org.mapstruct.Mapper;
import pe.com.limago.datalake.dto.EtlJobDTO;
import pe.com.limago.datalake.entity.EtlJob;

import java.util.List;

@Mapper(componentModel = "spring")
public interface EtlJobMapper {
    EtlJobDTO toDto(EtlJob entity);
    List<EtlJobDTO> toDtoList(List<EtlJob> entities);
}
