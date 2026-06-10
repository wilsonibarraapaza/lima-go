package pe.com.limago.admin.mapper;

import org.mapstruct.Mapper;
import pe.com.limago.admin.dto.BusinessRuleDTO;
import pe.com.limago.admin.dto.SystemParameterDTO;
import pe.com.limago.admin.entity.BusinessRule;
import pe.com.limago.admin.entity.SystemParameter;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AdminMapper {
    SystemParameterDTO toSystemParameterDto(SystemParameter entity);
    List<SystemParameterDTO> toSystemParameterDtoList(List<SystemParameter> entities);

    BusinessRuleDTO toBusinessRuleDto(BusinessRule entity);
    List<BusinessRuleDTO> toBusinessRuleDtoList(List<BusinessRule> entities);
}
