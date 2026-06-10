package pe.com.limago.ml.mapper;

import org.mapstruct.Mapper;
import pe.com.limago.ml.dto.MlModelDTO;
import pe.com.limago.ml.entity.MlModel;

import java.util.List;

@Mapper(componentModel = "spring")
public interface MlModelMapper {
    MlModelDTO toDto(MlModel entity);
    List<MlModelDTO> toDtoList(List<MlModel> entities);
}
