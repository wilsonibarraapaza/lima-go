package pe.com.limago.observability.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.com.limago.observability.dto.ApiRequestLogDTO;
import pe.com.limago.observability.dto.AuditLogDTO;
import pe.com.limago.observability.dto.ServiceHealthLogDTO;
import pe.com.limago.observability.entity.ServiceHealthLog;
import pe.com.limago.observability.mapper.ObservabilityMapper;
import pe.com.limago.observability.repository.ApiRequestLogRepository;
import pe.com.limago.observability.repository.AuditLogRepository;
import pe.com.limago.observability.repository.ServiceHealthLogRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ObservabilityService {

    private final ApiRequestLogRepository apiRequestLogRepository;
    private final ServiceHealthLogRepository serviceHealthLogRepository;
    private final AuditLogRepository auditLogRepository;
    private final ObservabilityMapper observabilityMapper;

    @Transactional(readOnly = true)
    public List<ApiRequestLogDTO> getRecentApiLogs(int limit) {
        Page<pe.com.limago.observability.entity.ApiRequestLog> page = apiRequestLogRepository.findAll(
                PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "createdAt"))
        );
        return observabilityMapper.toApiRequestLogDtoList(page.getContent());
    }

    @Transactional(readOnly = true)
    public List<AuditLogDTO> getRecentAuditLogs(int limit) {
        Page<pe.com.limago.observability.entity.AuditLog> page = auditLogRepository.findAll(
                PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "createdAt"))
        );
        return observabilityMapper.toAuditLogDtoList(page.getContent());
    }

    @Transactional
    public List<ServiceHealthLogDTO> checkServiceHealth() {
        // En MVP, simulamos un check the health de los microservicios
        String[] services = {"catalog-service", "operations-service", "events-service", "ml-service"};
        
        for (String srv : services) {
            ServiceHealthLog log = new ServiceHealthLog();
            log.setServiceName(srv);
            log.setStatus("UP");
            log.setLatencyMs((int) (Math.random() * 50) + 10);
            log.setMessage("Service is operating normally");
            serviceHealthLogRepository.save(log);
        }

        Page<ServiceHealthLog> page = serviceHealthLogRepository.findAll(
                PageRequest.of(0, services.length, Sort.by(Sort.Direction.DESC, "checkedAt"))
        );
        
        return observabilityMapper.toServiceHealthLogDtoList(page.getContent());
    }
}
