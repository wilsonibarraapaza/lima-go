package pe.com.limago.operations.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import pe.com.limago.catalog.entity.Route;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "route_status", schema = "limago")
public class RouteStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id", nullable = false, unique = true)
    private Route route;

    @Column(nullable = false)
    private String status = "NORMAL";

    @Column(nullable = false)
    private String congestionLevel = "LOW";

    @Column(nullable = false)
    private String occupancyLevel = "LOW";

    private Integer currentEtaMinutes;

    @Column(nullable = false)
    private Integer activeVehiclesCount = 0;

    @Column(name = "last_event_id")
    private UUID lastEventId;

    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
