package pe.com.limago.observability.mapper;

import org.mapstruct.Mapper;
import pe.com.limago.observability.dto.ApiRequestLogDTO;
import pe.com.limago.observability.dto.AuditLogDTO;
import pe.com.limago.observability.dto.ServiceHealthLogDTO;
import pe.com.limago.observability.entity.ApiRequestLog;
import pe.com.limago.observability.entity.AuditLog;
import pe.com.limago.observability.entity.ServiceHealthLog;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ObservabilityMapper {
    ApiRequestLogDTO toApiRequestLogDto(ApiRequestLog entity);
    List<ApiRequestLogDTO> toApiRequestLogDtoList(List<ApiRequestLog> entities);

    ServiceHealthLogDTO toServiceHealthLogDto(ServiceHealthLog entity);
    List<ServiceHealthLogDTO> toServiceHealthLogDtoList(List<ServiceHealthLog> entities);

    AuditLogDTO toAuditLogDto(AuditLog entity);
    List<AuditLogDTO> toAuditLogDtoList(List<AuditLog> entities);
}
