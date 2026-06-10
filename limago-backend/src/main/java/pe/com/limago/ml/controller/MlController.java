package pe.com.limago.ml.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.com.limago.common.dto.ApiResponse;
import pe.com.limago.ml.dto.MlModelDTO;
import pe.com.limago.ml.dto.ModelVersionDTO;
import pe.com.limago.ml.service.MlService;

import java.util.List;

@RestController
@RequestMapping("/api/ml")
@RequiredArgsConstructor
public class MlController {

    private final MlService mlService;

    @GetMapping("/models")
    public ResponseEntity<ApiResponse<List<MlModelDTO>>> getModels() {
        List<MlModelDTO> models = mlService.getAllModels();
        return ResponseEntity.ok(new ApiResponse<>(true, "Lista de modelos de Machine Learning", models));
    }

    @PostMapping("/models")
    public ResponseEntity<ApiResponse<MlModelDTO>> registerModel(
            @RequestParam String code,
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam String type) {
        MlModelDTO model = mlService.registerModel(code, name, description, type);
        return new ResponseEntity<>(new ApiResponse<>(true, "Modelo registrado", model), HttpStatus.CREATED);
    }

    @PostMapping("/models/{modelId}/versions")
    public ResponseEntity<ApiResponse<ModelVersionDTO>> registerModelVersion(
            @PathVariable Long modelId,
            @RequestParam String version,
            @RequestParam(required = false) String hyperparameters,
            @RequestParam(required = false) String metrics,
            @RequestParam String artifactPath) {
        ModelVersionDTO modelVersion = mlService.registerModelVersion(modelId, version, hyperparameters, metrics, artifactPath);
        return new ResponseEntity<>(new ApiResponse<>(true, "Versión de modelo registrada", modelVersion), HttpStatus.CREATED);
    }
}
