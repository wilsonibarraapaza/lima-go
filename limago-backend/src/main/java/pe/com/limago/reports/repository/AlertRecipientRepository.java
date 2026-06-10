package pe.com.limago.reports.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.reports.entity.AlertRecipient;

import java.util.UUID;

public interface AlertRecipientRepository extends JpaRepository<AlertRecipient, Long> {
}
