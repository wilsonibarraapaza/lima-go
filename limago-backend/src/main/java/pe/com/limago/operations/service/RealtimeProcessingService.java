package pe.com.limago.operations.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.com.limago.events.entity.EventProcessingLog;
import pe.com.limago.events.entity.OperationalEvent;
import pe.com.limago.events.repository.EventProcessingLogRepository;
import pe.com.limago.operations.entity.RouteStatus;
import pe.com.limago.operations.repository.RouteStatusRepository;
import pe.com.limago.reports.entity.Alert;
import pe.com.limago.reports.repository.AlertRepository;
import pe.com.limago.features.entity.FeatureDefinition;
import pe.com.limago.features.entity.OnlineFeature;
import pe.com.limago.features.repository.FeatureDefinitionRepository;
import pe.com.limago.features.repository.OnlineFeatureRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RealtimeProcessingService {

    private final RouteStatusRepository routeStatusRepository;
    private final EventProcessingLogRepository processingLogRepository;
    private final AlertRepository alertRepository;
    private final FeatureDefinitionRepository featureDefinitionRepository;
    private final OnlineFeatureRepository onlineFeatureRepository;

    @Transactional
    public void processVehicleLocationEvent(OperationalEvent event, BigDecimal speedKmh) {
        EventProcessingLog log = new EventProcessingLog();
        log.setEvent(event);
        log.setConsumerName("RealtimeProcessingService");
        log.setProcessingStatus("PROCESSING");
        log = processingLogRepository.save(log);

        try {
            if (event.getRoute() != null) {
                updateRouteStatusAndFeatures(event.getRoute().getId(), speedKmh, event);
            }
            log.setProcessingStatus("SUCCESS");
        } catch (Exception e) {
            log.setProcessingStatus("ERROR");
            log.setErrorMessage(e.getMessage());
        } finally {
            log.setFinishedAt(LocalDateTime.now());
            processingLogRepository.save(log);
        }
    }

    private void updateRouteStatusAndFeatures(Long routeId, BigDecimal speedKmh, OperationalEvent event) {
        RouteStatus status = routeStatusRepository.findByRouteId(routeId)
                .orElseGet(() -> {
                    RouteStatus newStatus = new RouteStatus();
                    newStatus.setRoute(event.getRoute());
                    newStatus.setActiveVehiclesCount(0);
                    return newStatus;
                });

        status.setLastEventId(event.getId());

        // Reglas de congestión
        if (speedKmh != null) {
            double speed = speedKmh.doubleValue();
            if (speed >= 25) {
                status.setCongestionLevel("LOW");
            } else if (speed >= 12) {
                status.setCongestionLevel("MEDIUM");
            } else {
                status.setCongestionLevel("HIGH");
                generateCongestionAlert(event);
            }
        }

        if (status.getActiveVehiclesCount() == 0) {
            status.setActiveVehiclesCount(1);
        }

        routeStatusRepository.save(status);
        
        updateOnlineFeature("route_congestion_level", "ROUTE", routeId.toString(), 
                "{\"level\": \"" + status.getCongestionLevel() + "\", \"speed\": " + speedKmh + "}", event);
    }

    private void generateCongestionAlert(OperationalEvent event) {
        // En un MVP real consultaríamos si ya hay alerta reciente. Por simplicidad la creamos.
        Alert alert = new Alert();
        alert.setAlertType("TRAFFIC_CONGESTION");
        alert.setSeverity("HIGH");
        alert.setTitle("Alta Congestión Detectada");
        alert.setMessage("Velocidad inusualmente baja reportada por vehículo en ruta " + event.getRoute().getCode());
        alert.setRoute(event.getRoute());
        alert.setValidFrom(LocalDateTime.now());
        alert.setValidUntil(LocalDateTime.now().plusHours(1));
        alert.setStatus("ACTIVE");
        
        alertRepository.save(alert);
    }

    private void updateOnlineFeature(String featureKey, String entityType, String entityId, String jsonValue, OperationalEvent event) {
        Optional<FeatureDefinition> featureDefOpt = featureDefinitionRepository.findByFeatureKey(featureKey);
        
        if (featureDefOpt.isEmpty()) {
            // Auto-crear feature definition si no existe para simplificar el MVP
            FeatureDefinition def = new FeatureDefinition();
            def.setFeatureKey(featureKey);
            def.setName("Nivel de congestión");
            def.setEntityType(entityType);
            def.setDataType("JSON");
            featureDefinitionRepository.save(def);
            featureDefOpt = Optional.of(def);
        }
        
        FeatureDefinition def = featureDefOpt.get();
        
        OnlineFeature onlineFeature = onlineFeatureRepository
                .findByEntityTypeAndEntityIdAndFeatureDefinitionFeatureKey(entityType, entityId, featureKey)
                .orElseGet(() -> {
                    OnlineFeature newFeature = new OnlineFeature();
                    newFeature.setFeatureDefinition(def);
                    newFeature.setEntityType(entityType);
                    newFeature.setEntityId(entityId);
                    return newFeature;
                });
                
        onlineFeature.setFeatureValue(jsonValue);
        onlineFeature.setEventId(event.getId());
        onlineFeature.setUpdatedAt(LocalDateTime.now());
        
        onlineFeatureRepository.save(onlineFeature);
    }
}
