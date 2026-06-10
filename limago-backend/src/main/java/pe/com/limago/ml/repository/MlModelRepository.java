package pe.com.limago.ml.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.ml.entity.MlModel;

public interface MlModelRepository extends JpaRepository<MlModel, Long> {
}
