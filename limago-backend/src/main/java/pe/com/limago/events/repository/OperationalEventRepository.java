package pe.com.limago.events.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.events.entity.OperationalEvent;

import java.util.UUID;

public interface OperationalEventRepository extends JpaRepository<OperationalEvent, UUID> {
}
