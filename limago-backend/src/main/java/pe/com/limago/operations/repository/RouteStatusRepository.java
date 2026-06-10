package pe.com.limago.operations.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.operations.entity.RouteStatus;

import java.util.Optional;

public interface RouteStatusRepository extends JpaRepository<RouteStatus, Long> {
    Optional<RouteStatus> findByRouteId(Long routeId);
}
