package pe.com.limago.operations.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.com.limago.common.dto.ApiResponse;
import pe.com.limago.common.exception.ResourceNotFoundException;
import pe.com.limago.operations.dto.GpsLocationRequest;
import pe.com.limago.operations.dto.RouteStatusDTO;
import pe.com.limago.operations.entity.RouteStatus;
import pe.com.limago.operations.mapper.RouteStatusMapper;
import pe.com.limago.operations.repository.RouteStatusRepository;
import pe.com.limago.operations.service.OperationsService;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class OperationsController {

    private final OperationsService operationsService;
    private final RouteStatusRepository routeStatusRepository;
    private final RouteStatusMapper routeStatusMapper;

    @PostMapping("/vehicle-locations")
    public ResponseEntity<ApiResponse<Void>> registerLocation(@Valid @RequestBody GpsLocationRequest request) {
        operationsService.processGpsLocation(request);
        return new ResponseEntity<>(new ApiResponse<>(true, "Ubicación GPS registrada y procesada", null), HttpStatus.CREATED);
    }

    @GetMapping("/route-status/{routeId}")
    public ResponseEntity<ApiResponse<RouteStatusDTO>> getRouteStatus(@PathVariable Long routeId) {
        RouteStatus status = routeStatusRepository.findByRouteId(routeId)
                .orElseThrow(() -> new ResourceNotFoundException("No hay estado activo para la ruta con id: " + routeId));
        
        return ResponseEntity.ok(new ApiResponse<>(true, "Estado de la ruta", routeStatusMapper.toDto(status)));
    }
}
