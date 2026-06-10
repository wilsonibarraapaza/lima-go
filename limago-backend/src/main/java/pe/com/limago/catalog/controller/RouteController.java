package pe.com.limago.catalog.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.com.limago.catalog.dto.CreateRouteRequest;
import pe.com.limago.catalog.dto.RouteDTO;
import pe.com.limago.catalog.service.RouteService;
import pe.com.limago.common.dto.ApiResponse;

import java.util.List;

@RestController
@RequestMapping("/api/routes")
@RequiredArgsConstructor
public class RouteController {

    private final RouteService routeService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<RouteDTO>>> getAllRoutes() {
        List<RouteDTO> routes = routeService.getAllRoutes();
        return ResponseEntity.ok(new ApiResponse<>(true, "Lista de rutas", routes));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RouteDTO>> getRouteById(@PathVariable Long id) {
        RouteDTO route = routeService.getRouteById(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Detalle de ruta", route));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<RouteDTO>> createRoute(@Valid @RequestBody CreateRouteRequest request) {
        RouteDTO route = routeService.createRoute(request);
        return new ResponseEntity<>(new ApiResponse<>(true, "Ruta creada", route), HttpStatus.CREATED);
    }

    @GetMapping("/{id}/stops")
    public ResponseEntity<ApiResponse<List<pe.com.limago.catalog.dto.RouteStopDTO>>> getRouteStops(@PathVariable Long id) {
        List<pe.com.limago.catalog.dto.RouteStopDTO> stops = routeService.getRouteStops(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Paraderos de la ruta", stops));
    }
}
