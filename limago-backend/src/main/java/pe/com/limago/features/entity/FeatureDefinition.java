package pe.com.limago.features.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "feature_definitions", schema = "limago")
public class FeatureDefinition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String featureKey;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(nullable = false)
    private String dataType = "NUMERIC";

    @Column(nullable = false)
    private String entityType = "ROUTE";

    @Column(nullable = false)
    private String updateFrequency = "REALTIME";

    @Column(nullable = false)
    private String status = "ACTIVE";

}
