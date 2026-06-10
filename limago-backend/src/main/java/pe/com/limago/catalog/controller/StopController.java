package pe.com.limago.catalog.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.com.limago.catalog.dto.CreateStopRequest;
import pe.com.limago.catalog.dto.StopDTO;
import pe.com.limago.catalog.service.StopService;
import pe.com.limago.common.dto.ApiResponse;

import java.util.List;

@RestController
@RequestMapping("/api/stops")
@RequiredArgsConstructor
public class StopController {

    private final StopService stopService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<StopDTO>>> getAllStops() {
        List<StopDTO> stops = stopService.getAllStops();
        return ResponseEntity.ok(new ApiResponse<>(true, "Lista de paraderos", stops));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StopDTO>> getStopById(@PathVariable Long id) {
        StopDTO stop = stopService.getStopById(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Detalle de paradero", stop));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<StopDTO>> createStop(@Valid @RequestBody CreateStopRequest request) {
        StopDTO stop = stopService.createStop(request);
        return new ResponseEntity<>(new ApiResponse<>(true, "Paradero creado", stop), HttpStatus.CREATED);
    }

    @GetMapping("/nearby")
    public ResponseEntity<ApiResponse<List<StopDTO>>> getNearbyStops(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(defaultValue = "500") double radiusMeters) {
        
        List<StopDTO> stops = stopService.getNearbyStops(lat, lon, radiusMeters);
        return ResponseEntity.ok(new ApiResponse<>(true, "Paraderos cercanos", stops));
    }
}
