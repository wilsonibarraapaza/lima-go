package pe.com.limago.datalake.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.datalake.entity.EtlJob;

import java.util.UUID;

public interface EtlJobRepository extends JpaRepository<EtlJob, UUID> {
}
