package pe.com.limago.events.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.com.limago.catalog.repository.RouteRepository;
import pe.com.limago.events.entity.EventType;
import pe.com.limago.events.entity.OperationalEvent;
import pe.com.limago.events.repository.EventTypeRepository;
import pe.com.limago.events.repository.OperationalEventRepository;
import pe.com.limago.operations.entity.Vehicle;
import pe.com.limago.operations.entity.VehicleLocation;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EventService {

    private final OperationalEventRepository eventRepository;
    private final EventTypeRepository eventTypeRepository;
    private final EventPublisherService publisherService;
    private final ObjectMapper objectMapper;

    @Transactional
    public OperationalEvent createVehicleLocationEvent(VehicleLocation location) {
        EventType eventType = eventTypeRepository.findByCode("vehicle_location_updated")
                .orElseGet(() -> {
                    EventType newType = new EventType();
                    newType.setCode("vehicle_location_updated");
                    newType.setName("Actualización de Ubicación de Vehículo");
                    newType.setCategory("GPS");
                    return eventTypeRepository.save(newType);
                });

        OperationalEvent event = new OperationalEvent();
        event.setEventType(eventType);
        event.setSource("GPS_DEVICE");
        event.setCorrelationId(UUID.randomUUID());
        event.setVehicle(location.getVehicle());
        event.setRoute(location.getRoute());
        event.setLatitude(location.getLatitude());
        event.setLongitude(location.getLongitude());
        event.setGeom(location.getGeom());
        event.setEventTime(location.getRecordedAt());

        try {
            String payload = objectMapper.writeValueAsString(location);
            event.setPayload(payload);
        } catch (JsonProcessingException e) {
            event.setPayload("{}");
        }

        event = eventRepository.save(event);
        
        // Simular publicación
        publisherService.publishEvent(event, "topic.operations.gps");

        return event;
    }
}
