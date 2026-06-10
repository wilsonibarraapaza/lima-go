package pe.com.limago.reports.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.com.limago.catalog.entity.Route;
import pe.com.limago.catalog.entity.Stop;
import pe.com.limago.catalog.repository.RouteRepository;
import pe.com.limago.catalog.repository.StopRepository;
import pe.com.limago.common.util.GeoUtils;
import pe.com.limago.reports.dto.CitizenReportDTO;
import pe.com.limago.reports.dto.CreateCitizenReportRequest;
import pe.com.limago.reports.entity.CitizenReport;
import pe.com.limago.reports.mapper.CitizenReportMapper;
import pe.com.limago.reports.repository.CitizenReportRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CitizenReportService {

    private final CitizenReportRepository citizenReportRepository;
    private final CitizenReportMapper citizenReportMapper;
    private final RouteRepository routeRepository;
    private final StopRepository stopRepository;

    @Transactional
    public CitizenReportDTO createReport(CreateCitizenReportRequest request) {
        CitizenReport report = citizenReportMapper.toEntity(request);
        
        report.setGeom(GeoUtils.createPoint(
                request.latitude().doubleValue(),
                request.longitude().doubleValue()
        ));
        
        if (request.routeId() != null) {
            Route route = routeRepository.findById(request.routeId()).orElse(null);
            report.setRoute(route);
        }

        if (request.stopId() != null) {
            Stop stop = stopRepository.findById(request.stopId()).orElse(null);
            report.setStop(stop);
        }

        report.setStatus("RECEIVED");
        
        report = citizenReportRepository.save(report);
        return citizenReportMapper.toDto(report);
    }

    @Transactional(readOnly = true)
    public List<CitizenReportDTO> getRecentReports() {
        return citizenReportMapper.toDtoList(citizenReportRepository.findAll());
    }
}
