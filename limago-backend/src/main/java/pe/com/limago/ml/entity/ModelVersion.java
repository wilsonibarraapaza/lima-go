package pe.com.limago.ml.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "model_versions", schema = "limago", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"model_id", "version"})
})
public class ModelVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "model_id", nullable = false)
    private MlModel model;

    @Column(nullable = false)
    private String version;

    @Column(columnDefinition = "jsonb")
    private String hyperparameters;

    @Column(columnDefinition = "jsonb")
    private String metrics;

    @Column(nullable = false)
    private String artifactPath;

    @Column(nullable = false)
    private String status = "TRAINED";

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
