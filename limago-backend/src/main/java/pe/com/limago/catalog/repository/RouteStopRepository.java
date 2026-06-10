package pe.com.limago.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.catalog.entity.RouteStop;

import java.util.List;

public interface RouteStopRepository extends JpaRepository<RouteStop, Long> {
    List<RouteStop> findByRouteIdOrderByStopOrderAsc(Long routeId);
}
