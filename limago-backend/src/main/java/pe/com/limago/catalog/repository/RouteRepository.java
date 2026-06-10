package pe.com.limago.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.catalog.entity.Route;

public interface RouteRepository extends JpaRepository<Route, Long> {
}
