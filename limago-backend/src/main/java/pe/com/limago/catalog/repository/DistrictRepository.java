package pe.com.limago.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.catalog.entity.District;

public interface DistrictRepository extends JpaRepository<District, Long> {
}
