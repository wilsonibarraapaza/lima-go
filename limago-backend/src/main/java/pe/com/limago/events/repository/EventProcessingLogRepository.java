package pe.com.limago.events.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.events.entity.EventProcessingLog;

import java.util.UUID;

public interface EventProcessingLogRepository extends JpaRepository<EventProcessingLog, UUID> {
}
