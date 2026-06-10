package pe.com.limago.operations.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.operations.entity.VehicleLocation;

import java.util.UUID;

public interface VehicleLocationRepository extends JpaRepository<VehicleLocation, UUID> {
    
    VehicleLocation findFirstByRouteIdOrderByRecordedAtDesc(Long routeId);
}
