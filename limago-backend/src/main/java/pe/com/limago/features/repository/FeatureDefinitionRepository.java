package pe.com.limago.features.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.features.entity.FeatureDefinition;

import java.util.Optional;

public interface FeatureDefinitionRepository extends JpaRepository<FeatureDefinition, Long> {
    Optional<FeatureDefinition> findByFeatureKey(String featureKey);
}
