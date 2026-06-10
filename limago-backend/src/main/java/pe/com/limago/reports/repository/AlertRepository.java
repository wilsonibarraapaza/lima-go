package pe.com.limago.reports.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.reports.entity.Alert;

import java.util.List;

public interface AlertRepository extends JpaRepository<Alert, java.util.UUID> {
    List<Alert> findByStatusOrderByCreatedAtDesc(String status);
}
