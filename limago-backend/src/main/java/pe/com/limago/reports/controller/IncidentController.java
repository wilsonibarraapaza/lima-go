package pe.com.limago.reports.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.com.limago.common.dto.ApiResponse;
import pe.com.limago.reports.dto.CreateIncidentRequest;
import pe.com.limago.reports.dto.IncidentDTO;
import pe.com.limago.reports.service.IncidentService;

import java.util.List;

@RestController
@RequestMapping("/api/reports/incidents")
@RequiredArgsConstructor
public class IncidentController {

    private final IncidentService incidentService;

    @PostMapping
    public ResponseEntity<ApiResponse<IncidentDTO>> createIncident(@Valid @RequestBody CreateIncidentRequest request) {
        IncidentDTO incident = incidentService.createIncident(request);
        return new ResponseEntity<>(new ApiResponse<>(true, "Incidente registrado", incident), HttpStatus.CREATED);
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<IncidentDTO>>> getActiveIncidents() {
        List<IncidentDTO> incidents = incidentService.getActiveIncidents();
        return ResponseEntity.ok(new ApiResponse<>(true, "Lista de incidentes activos", incidents));
    }
}
