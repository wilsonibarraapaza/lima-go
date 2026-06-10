package pe.com.limago.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.catalog.entity.Zone;

public interface ZoneRepository extends JpaRepository<Zone, Long> {
}
