package pe.com.limago.reports.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.com.limago.reports.dto.AlertDTO;
import pe.com.limago.reports.mapper.AlertMapper;
import pe.com.limago.reports.repository.AlertRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AlertService {

    private final AlertRepository alertRepository;
    private final AlertMapper alertMapper;

    @Transactional(readOnly = true)
    public List<AlertDTO> getActiveAlerts() {
        return alertMapper.toDtoList(alertRepository.findByStatusOrderByCreatedAtDesc("ACTIVE"));
    }
}
