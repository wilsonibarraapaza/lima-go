package pe.com.limago.operations.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.operations.entity.Driver;

public interface DriverRepository extends JpaRepository<Driver, Long> {
}
