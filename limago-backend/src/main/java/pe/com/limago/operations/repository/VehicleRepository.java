package pe.com.limago.operations.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.operations.entity.Vehicle;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
}
