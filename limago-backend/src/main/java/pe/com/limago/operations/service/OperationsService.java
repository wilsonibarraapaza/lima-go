package pe.com.limago.operations.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.com.limago.catalog.entity.Route;
import pe.com.limago.catalog.repository.RouteRepository;
import pe.com.limago.common.exception.ResourceNotFoundException;
import pe.com.limago.common.util.GeoUtils;
import pe.com.limago.events.entity.OperationalEvent;
import pe.com.limago.events.service.EventService;
import pe.com.limago.operations.dto.GpsLocationRequest;
import pe.com.limago.operations.entity.Vehicle;
import pe.com.limago.operations.entity.VehicleLocation;
import pe.com.limago.operations.repository.VehicleLocationRepository;
import pe.com.limago.operations.repository.VehicleRepository;

@Service
@RequiredArgsConstructor
public class OperationsService {

    private final VehicleLocationRepository locationRepository;
    private final VehicleRepository vehicleRepository;
    private final RouteRepository routeRepository;
    private final EventService eventService;
    private final RealtimeProcessingService realtimeProcessingService;

    @Transactional
    public void processGpsLocation(GpsLocationRequest request) {
        Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehículo no encontrado"));

        Route route = null;
        if (request.routeId() != null) {
            route = routeRepository.findById(request.routeId()).orElse(null);
        }

        VehicleLocation location = new VehicleLocation();
        location.setVehicle(vehicle);
        location.setRoute(route);
        location.setLatitude(request.latitude());
        location.setLongitude(request.longitude());
        location.setGeom(GeoUtils.createPoint(request.latitude().doubleValue(), request.longitude().doubleValue()));
        location.setSpeedKmh(request.speedKmh());
        location.setHeading(request.heading());
        location.setOccupancyLevel(request.occupancyLevel());
        location.setRecordedAt(request.recordedAt());

        location = locationRepository.save(location);

        // Generar evento
        OperationalEvent event = eventService.createVehicleLocationEvent(location);

        // Procesar evento en tiempo real
        realtimeProcessingService.processVehicleLocationEvent(event, request.speedKmh());
    }
}
