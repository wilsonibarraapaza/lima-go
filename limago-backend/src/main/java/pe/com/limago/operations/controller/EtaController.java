package pe.com.limago.operations.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.com.limago.common.dto.ApiResponse;
import pe.com.limago.operations.dto.EtaResponseDTO;
import pe.com.limago.operations.service.EtaService;

@RestController
@RequestMapping("/api/operations/eta")
@RequiredArgsConstructor
public class EtaController {

    private final EtaService etaService;

    @GetMapping
    public ResponseEntity<ApiResponse<EtaResponseDTO>> getEta(
            @RequestParam Long routeId, 
            @RequestParam Long stopId) {
        EtaResponseDTO eta = etaService.calculateEta(routeId, stopId);
        return ResponseEntity.ok(new ApiResponse<>(true, "Cálculo de ETA exitoso", eta));
    }
}
