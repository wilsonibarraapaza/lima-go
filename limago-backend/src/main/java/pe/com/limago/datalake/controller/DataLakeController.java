package pe.com.limago.datalake.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.com.limago.common.dto.ApiResponse;
import pe.com.limago.datalake.dto.DataLakeFileDTO;
import pe.com.limago.datalake.dto.EtlJobDTO;
import pe.com.limago.datalake.service.DataLakeService;
import pe.com.limago.datalake.service.EtlJobService;

import java.util.List;

@RestController
@RequestMapping("/api/datalake")
@RequiredArgsConstructor
public class DataLakeController {

    private final DataLakeService dataLakeService;
    private final EtlJobService etlJobService;

    @GetMapping("/files")
    public ResponseEntity<ApiResponse<List<DataLakeFileDTO>>> getFiles() {
        List<DataLakeFileDTO> files = dataLakeService.getAllFiles();
        return ResponseEntity.ok(new ApiResponse<>(true, "Archivos del Data Lake", files));
    }

    @GetMapping("/jobs")
    public ResponseEntity<ApiResponse<List<EtlJobDTO>>> getJobs() {
        List<EtlJobDTO> jobs = etlJobService.getAllJobs();
        return ResponseEntity.ok(new ApiResponse<>(true, "Trabajos ETL", jobs));
    }

    @PostMapping("/jobs/simulate")
    public ResponseEntity<ApiResponse<EtlJobDTO>> simulateJob(
            @RequestParam String jobName,
            @RequestParam String sourceZone,
            @RequestParam String targetZone) {
        EtlJobDTO job = etlJobService.startSimulatedJob(jobName, sourceZone, targetZone);
        return new ResponseEntity<>(new ApiResponse<>(true, "Trabajo ETL iniciado", job), HttpStatus.CREATED);
    }
}
