package pe.com.limago.features.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.features.entity.OnlineFeature;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OnlineFeatureRepository extends JpaRepository<OnlineFeature, UUID> {
    Optional<OnlineFeature> findByEntityTypeAndEntityIdAndFeatureDefinitionFeatureKey(String entityType, String entityId, String featureKey);
    List<OnlineFeature> findByEntityTypeAndEntityId(String entityType, String entityId);
}
