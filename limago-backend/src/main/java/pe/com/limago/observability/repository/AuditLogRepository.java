package pe.com.limago.observability.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.observability.entity.AuditLog;

import java.util.UUID;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {
}
