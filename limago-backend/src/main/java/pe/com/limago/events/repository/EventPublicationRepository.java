package pe.com.limago.events.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.events.entity.EventPublication;

import java.util.UUID;

public interface EventPublicationRepository extends JpaRepository<EventPublication, UUID> {
}
