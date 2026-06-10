package pe.com.limago.catalog.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.com.limago.catalog.dto.DistrictDTO;
import pe.com.limago.catalog.mapper.DistrictMapper;
import pe.com.limago.catalog.repository.DistrictRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DistrictService {

    private final DistrictRepository districtRepository;
    private final DistrictMapper districtMapper;

    @Transactional(readOnly = true)
    public List<DistrictDTO> getAllDistricts() {
        return districtMapper.toDtoList(districtRepository.findAll());
    }
}
