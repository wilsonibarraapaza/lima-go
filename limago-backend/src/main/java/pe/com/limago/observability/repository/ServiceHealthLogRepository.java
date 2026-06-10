package pe.com.limago.observability.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.observability.entity.ServiceHealthLog;

import java.util.UUID;

public interface ServiceHealthLogRepository extends JpaRepository<ServiceHealthLog, UUID> {
}
