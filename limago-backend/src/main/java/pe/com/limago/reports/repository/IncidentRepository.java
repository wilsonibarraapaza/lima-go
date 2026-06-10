package pe.com.limago.reports.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.reports.entity.Incident;

public interface IncidentRepository extends JpaRepository<Incident, java.util.UUID> {
    java.util.List<Incident> findByStatus(String status);
}
