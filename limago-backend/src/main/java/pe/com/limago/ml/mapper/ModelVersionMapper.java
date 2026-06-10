package pe.com.limago.ml.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import pe.com.limago.ml.dto.ModelVersionDTO;
import pe.com.limago.ml.entity.ModelVersion;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ModelVersionMapper {
    @Mapping(source = "model.id", target = "modelId")
    ModelVersionDTO toDto(ModelVersion entity);
    List<ModelVersionDTO> toDtoList(List<ModelVersion> entities);
}
