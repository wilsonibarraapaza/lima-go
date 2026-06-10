package pe.com.limago.ml.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.com.limago.common.exception.ResourceNotFoundException;
import pe.com.limago.ml.dto.MlModelDTO;
import pe.com.limago.ml.dto.ModelVersionDTO;
import pe.com.limago.ml.entity.MlModel;
import pe.com.limago.ml.entity.ModelVersion;
import pe.com.limago.ml.mapper.MlModelMapper;
import pe.com.limago.ml.mapper.ModelVersionMapper;
import pe.com.limago.ml.repository.MlModelRepository;
import pe.com.limago.ml.repository.ModelVersionRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MlService {

    private final MlModelRepository mlModelRepository;
    private final ModelVersionRepository modelVersionRepository;
    private final MlModelMapper mlModelMapper;
    private final ModelVersionMapper modelVersionMapper;

    @Transactional(readOnly = true)
    public List<MlModelDTO> getAllModels() {
        return mlModelMapper.toDtoList(mlModelRepository.findAll());
    }

    @Transactional
    public MlModelDTO registerModel(String code, String name, String description, String type) {
        MlModel model = new MlModel();
        model.setModelCode(code);
        model.setName(name);
        model.setDescription(description);
        model.setModelType(type);
        model.setStatus("ACTIVE");
        
        model = mlModelRepository.save(model);
        return mlModelMapper.toDto(model);
    }

    @Transactional
    public ModelVersionDTO registerModelVersion(Long modelId, String version, String hyperparameters, String metrics, String artifactPath) {
        MlModel model = mlModelRepository.findById(modelId)
                .orElseThrow(() -> new ResourceNotFoundException("Modelo no encontrado con id: " + modelId));

        ModelVersion modelVersion = new ModelVersion();
        modelVersion.setModel(model);
        modelVersion.setVersion(version);
        modelVersion.setHyperparameters(hyperparameters);
        modelVersion.setMetrics(metrics);
        modelVersion.setArtifactPath(artifactPath);
        modelVersion.setStatus("TRAINED");

        modelVersion = modelVersionRepository.save(modelVersion);
        return modelVersionMapper.toDto(modelVersion);
    }
}
