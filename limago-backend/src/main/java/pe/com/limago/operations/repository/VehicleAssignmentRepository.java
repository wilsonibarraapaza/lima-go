package pe.com.limago.operations.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.operations.entity.VehicleAssignment;

public interface VehicleAssignmentRepository extends JpaRepository<VehicleAssignment, Long> {
}
