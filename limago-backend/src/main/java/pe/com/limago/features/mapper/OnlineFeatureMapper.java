package pe.com.limago.features.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import pe.com.limago.features.dto.OnlineFeatureDTO;
import pe.com.limago.features.entity.OnlineFeature;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OnlineFeatureMapper {

    @Mapping(target = "featureKey", source = "featureDefinition.featureKey")
    OnlineFeatureDTO toDto(OnlineFeature entity);

    List<OnlineFeatureDTO> toDtoList(List<OnlineFeature> entities);
}
