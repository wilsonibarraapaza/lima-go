package pe.com.limago.ml.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.ml.entity.ModelVersion;

import java.util.UUID;

public interface ModelVersionRepository extends JpaRepository<ModelVersion, UUID> {
}
