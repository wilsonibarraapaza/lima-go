package pe.com.limago.reports.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.com.limago.common.dto.ApiResponse;
import pe.com.limago.reports.dto.CitizenReportDTO;
import pe.com.limago.reports.dto.CreateCitizenReportRequest;
import pe.com.limago.reports.service.CitizenReportService;

import java.util.List;

@RestController
@RequestMapping("/api/reports/citizen")
@RequiredArgsConstructor
public class CitizenReportController {

    private final CitizenReportService citizenReportService;

    @PostMapping
    public ResponseEntity<ApiResponse<CitizenReportDTO>> createReport(@Valid @RequestBody CreateCitizenReportRequest request) {
        CitizenReportDTO report = citizenReportService.createReport(request);
        return new ResponseEntity<>(new ApiResponse<>(true, "Reporte recibido", report), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CitizenReportDTO>>> getRecentReports() {
        List<CitizenReportDTO> reports = citizenReportService.getRecentReports();
        return ResponseEntity.ok(new ApiResponse<>(true, "Lista de reportes", reports));
    }
}
