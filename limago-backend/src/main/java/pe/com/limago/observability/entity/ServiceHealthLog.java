package pe.com.limago.observability.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "service_health_logs", schema = "limago")
public class ServiceHealthLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String serviceName;

    @Column(nullable = false)
    private String status;

    private Integer latencyMs;

    private String message;

    @Column(nullable = false, updatable = false)
    private LocalDateTime checkedAt = LocalDateTime.now();

    @PrePersist
    protected void onCreate() {
        checkedAt = LocalDateTime.now();
    }
}
