package pe.com.limago.reports.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.com.limago.common.dto.ApiResponse;
import pe.com.limago.reports.dto.AlertDTO;
import pe.com.limago.reports.service.AlertService;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<AlertDTO>>> getActiveAlerts() {
        List<AlertDTO> alerts = alertService.getActiveAlerts();
        return ResponseEntity.ok(new ApiResponse<>(true, "Alertas activas", alerts));
    }
}
