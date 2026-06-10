package pe.com.limago.features.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.com.limago.common.dto.ApiResponse;
import pe.com.limago.features.dto.OnlineFeatureDTO;
import pe.com.limago.features.service.FeatureService;

import java.util.List;

@RestController
@RequestMapping("/api/features")
@RequiredArgsConstructor
public class FeatureController {

    private final FeatureService featureService;

    @GetMapping("/online/{entityType}/{entityId}")
    public ResponseEntity<ApiResponse<List<OnlineFeatureDTO>>> getOnlineFeatures(
            @PathVariable String entityType,
            @PathVariable String entityId) {
            
        List<OnlineFeatureDTO> features = featureService.getFeatures(entityType, entityId);
        return ResponseEntity.ok(new ApiResponse<>(true, "Features online", features));
    }
}
