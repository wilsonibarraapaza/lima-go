package pe.com.limago.events.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.events.entity.EventType;

import java.util.Optional;

public interface EventTypeRepository extends JpaRepository<EventType, Long> {
    Optional<EventType> findByCode(String code);
}
