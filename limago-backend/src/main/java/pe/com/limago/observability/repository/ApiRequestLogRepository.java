package pe.com.limago.observability.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.observability.entity.ApiRequestLog;

import java.util.UUID;

public interface ApiRequestLogRepository extends JpaRepository<ApiRequestLog, UUID> {
}
