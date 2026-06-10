package pe.com.limago.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.catalog.entity.TransportOperator;

public interface TransportOperatorRepository extends JpaRepository<TransportOperator, Long> {
}
