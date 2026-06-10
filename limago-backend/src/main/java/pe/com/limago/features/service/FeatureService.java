package pe.com.limago.features.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.com.limago.features.dto.OnlineFeatureDTO;
import pe.com.limago.features.mapper.OnlineFeatureMapper;
import pe.com.limago.features.repository.OnlineFeatureRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FeatureService {

    private final OnlineFeatureRepository onlineFeatureRepository;
    private final OnlineFeatureMapper onlineFeatureMapper;

    @Transactional(readOnly = true)
    public List<OnlineFeatureDTO> getFeatures(String entityType, String entityId) {
        return onlineFeatureMapper.toDtoList(
            onlineFeatureRepository.findByEntityTypeAndEntityId(entityType, entityId)
        );
    }
}
