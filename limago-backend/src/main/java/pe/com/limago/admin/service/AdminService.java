package pe.com.limago.admin.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.com.limago.admin.dto.BusinessRuleDTO;
import pe.com.limago.admin.dto.SystemParameterDTO;
import pe.com.limago.admin.entity.SystemParameter;
import pe.com.limago.admin.mapper.AdminMapper;
import pe.com.limago.admin.repository.BusinessRuleRepository;
import pe.com.limago.admin.repository.SystemParameterRepository;
import pe.com.limago.common.exception.ResourceNotFoundException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final SystemParameterRepository systemParameterRepository;
    private final BusinessRuleRepository businessRuleRepository;
    private final AdminMapper adminMapper;

    @Transactional(readOnly = true)
    public List<SystemParameterDTO> getAllParameters() {
        return adminMapper.toSystemParameterDtoList(systemParameterRepository.findAll());
    }

    @Transactional
    public SystemParameterDTO updateParameter(String key, String value) {
        SystemParameter parameter = systemParameterRepository.findByParamKey(key)
                .orElseGet(() -> {
                    SystemParameter newParam = new SystemParameter();
                    newParam.setParamKey(key);
                    return newParam;
                });
                
        parameter.setParamValue(value);
        parameter = systemParameterRepository.save(parameter);
        
        return adminMapper.toSystemParameterDto(parameter);
    }

    @Transactional(readOnly = true)
    public List<BusinessRuleDTO> getAllRules() {
        return adminMapper.toBusinessRuleDtoList(businessRuleRepository.findAll());
    }
}
