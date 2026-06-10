package pe.com.limago.operations.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.com.limago.catalog.entity.Stop;
import pe.com.limago.catalog.repository.StopRepository;
import pe.com.limago.common.exception.ResourceNotFoundException;
import pe.com.limago.operations.dto.EtaResponseDTO;
import pe.com.limago.operations.entity.VehicleLocation;
import pe.com.limago.operations.repository.VehicleLocationRepository;

@Service
@RequiredArgsConstructor
public class EtaService {

    private final VehicleLocationRepository vehicleLocationRepository;
    private final StopRepository stopRepository;
    private final org.springframework.web.client.RestTemplate restTemplate;

    @Transactional(readOnly = true)
    public EtaResponseDTO calculateEta(Long routeId, Long stopId) {
        Stop stop = stopRepository.findById(stopId)
                .orElseThrow(() -> new ResourceNotFoundException("Paradero no encontrado: " + stopId));

        VehicleLocation lastLocation = vehicleLocationRepository.findFirstByRouteIdOrderByRecordedAtDesc(routeId);
        
        if (lastLocation == null) {
            throw new ResourceNotFoundException("No hay vehículos activos reportando ubicación en la ruta: " + routeId);
        }

        double speed = (lastLocation.getSpeedKmh() != null && lastLocation.getSpeedKmh().doubleValue() > 0) 
                        ? lastLocation.getSpeedKmh().doubleValue() 
                        : 20.0;

        // Armar el request para la API de Python
        pe.com.limago.operations.dto.MlPredictionRequestDTO requestDTO = pe.com.limago.operations.dto.MlPredictionRequestDTO.builder()
                .routeId(routeId)
                .stopId(stopId)
                .vehicleLat(lastLocation.getLatitude().doubleValue())
                .vehicleLon(lastLocation.getLongitude().doubleValue())
                .stopLat(stop.getLatitude().doubleValue())
                .stopLon(stop.getLongitude().doubleValue())
                .currentSpeedKmh(speed)
                .timeOfDay(java.time.LocalTime.now().toString())
                .weatherConditions("CLEAR")
                .build();

        // Llamar al microservicio de Python
        String pythonApiUrl = "http://localhost:8001/predict/eta";
        pe.com.limago.operations.dto.MlPredictionResponseDTO mlResponse;
        
        try {
            mlResponse = restTemplate.postForObject(pythonApiUrl, requestDTO, pe.com.limago.operations.dto.MlPredictionResponseDTO.class);
        } catch (Exception e) {
            throw new RuntimeException("Error al comunicarse con el microservicio de IA en Python: " + e.getMessage());
        }

        if (mlResponse == null) {
            throw new RuntimeException("La respuesta del modelo de IA fue nula.");
        }

        return EtaResponseDTO.builder()
                .routeId(routeId)
                .stopId(stopId)
                .vehiclePlate(lastLocation.getVehicle() != null ? lastLocation.getVehicle().getPlateNumber() : "N/A")
                .distanceMeters(mlResponse.getDistanceMeters())
                .estimatedMinutes(mlResponse.getEstimatedMinutes())
                .build();
    }
}
