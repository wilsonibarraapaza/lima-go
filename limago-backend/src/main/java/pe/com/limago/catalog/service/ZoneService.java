package pe.com.limago.catalog.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.com.limago.catalog.dto.ZoneDTO;
import pe.com.limago.catalog.mapper.ZoneMapper;
import pe.com.limago.catalog.repository.ZoneRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ZoneService {

    private final ZoneRepository zoneRepository;
    private final ZoneMapper zoneMapper;

    @Transactional(readOnly = true)
    public List<ZoneDTO> getAllZones() {
        return zoneMapper.toDtoList(zoneRepository.findAll());
    }
}
