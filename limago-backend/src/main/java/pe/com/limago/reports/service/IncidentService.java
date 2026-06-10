package pe.com.limago.reports.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.com.limago.catalog.entity.Route;
import pe.com.limago.catalog.entity.Stop;
import pe.com.limago.catalog.repository.RouteRepository;
import pe.com.limago.catalog.repository.StopRepository;
import pe.com.limago.common.util.GeoUtils;
import pe.com.limago.reports.dto.CreateIncidentRequest;
import pe.com.limago.reports.dto.IncidentDTO;
import pe.com.limago.reports.entity.Incident;
import pe.com.limago.reports.mapper.IncidentMapper;
import pe.com.limago.reports.repository.IncidentRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final IncidentMapper incidentMapper;
    private final RouteRepository routeRepository;
    private final StopRepository stopRepository;

    @Transactional
    public IncidentDTO createIncident(CreateIncidentRequest request) {
        Incident incident = incidentMapper.toEntity(request);
        
        incident.setGeom(GeoUtils.createPoint(
                request.latitude().doubleValue(),
                request.longitude().doubleValue()
        ));

        if (request.routeId() != null) {
            Route route = routeRepository.findById(request.routeId()).orElse(null);
            incident.setRoute(route);
        }

        if (request.stopId() != null) {
            Stop stop = stopRepository.findById(request.stopId()).orElse(null);
            incident.setStop(stop);
        }

        incident.setStatus("OPEN");
        incident.setStartedAt(LocalDateTime.now());
        
        incident = incidentRepository.save(incident);
        return incidentMapper.toDto(incident);
    }

    @Transactional(readOnly = true)
    public List<IncidentDTO> getActiveIncidents() {
        return incidentMapper.toDtoList(incidentRepository.findByStatus("OPEN"));
    }
}
