package pe.com.limago.operations.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.operations.entity.Trip;

import java.util.UUID;

public interface TripRepository extends JpaRepository<Trip, UUID> {
}
