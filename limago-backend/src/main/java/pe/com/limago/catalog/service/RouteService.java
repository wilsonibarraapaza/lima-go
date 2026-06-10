package pe.com.limago.catalog.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.com.limago.catalog.dto.CreateRouteRequest;
import pe.com.limago.catalog.dto.RouteDTO;
import pe.com.limago.catalog.entity.Route;
import pe.com.limago.catalog.mapper.RouteMapper;
import pe.com.limago.catalog.repository.RouteRepository;
import pe.com.limago.common.exception.ResourceNotFoundException;
import pe.com.limago.common.util.GeoUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RouteService {

    private final RouteRepository routeRepository;
    private final RouteMapper routeMapper;
    private final pe.com.limago.catalog.repository.RouteStopRepository routeStopRepository;
    private final pe.com.limago.catalog.mapper.RouteStopMapper routeStopMapper;

    @Transactional(readOnly = true)
    public List<RouteDTO> getAllRoutes() {
        return routeMapper.toDtoList(routeRepository.findAll());
    }

    @Transactional(readOnly = true)
    public RouteDTO getRouteById(Long id) {
        Route route = routeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ruta no encontrada con id: " + id));
        return routeMapper.toDto(route);
    }

    @Transactional
    public RouteDTO createRoute(CreateRouteRequest request) {
        Route route = routeMapper.toEntity(request);
        
        route.setOriginGeom(GeoUtils.createPoint(
                request.originLatitude().doubleValue(),
                request.originLongitude().doubleValue()
        ));
        
        route.setDestinationGeom(GeoUtils.createPoint(
                request.destinationLatitude().doubleValue(),
                request.destinationLongitude().doubleValue()
        ));
        
        route.setStatus("ACTIVE");
        
        route = routeRepository.save(route);
        return routeMapper.toDto(route);
    }

    @Transactional(readOnly = true)
    public List<pe.com.limago.catalog.dto.RouteStopDTO> getRouteStops(Long routeId) {
        if (!routeRepository.existsById(routeId)) {
            throw new ResourceNotFoundException("Ruta no encontrada con id: " + routeId);
        }
        return routeStopMapper.toDtoList(routeStopRepository.findByRouteIdOrderByStopOrderAsc(routeId));
    }
}
