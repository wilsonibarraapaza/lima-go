package pe.com.limago.catalog.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.com.limago.catalog.dto.CreateStopRequest;
import pe.com.limago.catalog.dto.StopDTO;
import pe.com.limago.catalog.entity.Stop;
import pe.com.limago.catalog.mapper.StopMapper;
import pe.com.limago.catalog.repository.StopRepository;
import pe.com.limago.common.exception.ResourceNotFoundException;
import pe.com.limago.common.util.GeoUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StopService {

    private final StopRepository stopRepository;
    private final StopMapper stopMapper;

    @Transactional(readOnly = true)
    public List<StopDTO> getAllStops() {
        return stopMapper.toDtoList(stopRepository.findAll());
    }

    @Transactional(readOnly = true)
    public StopDTO getStopById(Long id) {
        Stop stop = stopRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paradero no encontrado con id: " + id));
        return stopMapper.toDto(stop);
    }

    @Transactional
    public StopDTO createStop(CreateStopRequest request) {
        Stop stop = stopMapper.toEntity(request);
        
        stop.setGeom(GeoUtils.createPoint(
                request.latitude().doubleValue(),
                request.longitude().doubleValue()
        ));
        
        stop.setStatus("ACTIVE");
        if (stop.getStopType() == null) {
            stop.setStopType("BUS_STOP");
        }
        
        stop = stopRepository.save(stop);
        return stopMapper.toDto(stop);
    }

    @Transactional(readOnly = true)
    public List<StopDTO> getNearbyStops(double lat, double lon, double radiusMeters) {
        List<Stop> stops = stopRepository.findNearbyStops(lat, lon, radiusMeters);
        return stopMapper.toDtoList(stops);
    }
}
