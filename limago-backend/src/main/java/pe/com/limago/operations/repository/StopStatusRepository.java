package pe.com.limago.operations.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.operations.entity.StopStatus;

import java.util.Optional;

public interface StopStatusRepository extends JpaRepository<StopStatus, Long> {
    Optional<StopStatus> findByStopId(Long stopId);
}
