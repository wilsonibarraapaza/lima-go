package pe.com.limago.observability.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.com.limago.common.dto.ApiResponse;
import pe.com.limago.observability.dto.ApiRequestLogDTO;
import pe.com.limago.observability.dto.AuditLogDTO;
import pe.com.limago.observability.dto.ServiceHealthLogDTO;
import pe.com.limago.observability.service.ObservabilityService;

import java.util.List;

@RestController
@RequestMapping("/api/observability")
@RequiredArgsConstructor
public class ObservabilityController {

    private final ObservabilityService observabilityService;

    @GetMapping("/api-logs")
    public ResponseEntity<ApiResponse<List<ApiRequestLogDTO>>> getApiLogs(
            @RequestParam(defaultValue = "50") int limit) {
        List<ApiRequestLogDTO> logs = observabilityService.getRecentApiLogs(limit);
        return ResponseEntity.ok(new ApiResponse<>(true, "Logs de API", logs));
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<ApiResponse<List<AuditLogDTO>>> getAuditLogs(
            @RequestParam(defaultValue = "50") int limit) {
        List<AuditLogDTO> logs = observabilityService.getRecentAuditLogs(limit);
        return ResponseEntity.ok(new ApiResponse<>(true, "Logs de Auditoría", logs));
    }

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<List<ServiceHealthLogDTO>>> checkHealth() {
        List<ServiceHealthLogDTO> health = observabilityService.checkServiceHealth();
        return ResponseEntity.ok(new ApiResponse<>(true, "Estado de servicios", health));
    }
}
