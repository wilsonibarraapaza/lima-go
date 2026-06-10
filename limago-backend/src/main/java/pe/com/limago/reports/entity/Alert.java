package pe.com.limago.reports.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import pe.com.limago.catalog.entity.Route;
import pe.com.limago.catalog.entity.Stop;
import pe.com.limago.catalog.entity.Zone;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "alerts", schema = "limago")
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private java.util.UUID id;

    @Column(nullable = false)
    private String alertType;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String message;

    @Column(nullable = false)
    private String severity = "INFO";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id")
    private Route route;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stop_id")
    private Stop stop;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "zone_id")
    private Zone zone;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "incident_id")
    private Incident incident;

    @Column(nullable = false)
    private String source = "SYSTEM";

    @Column(nullable = false)
    private String status = "ACTIVE";

    private LocalDateTime validFrom;
    private LocalDateTime validUntil;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (validFrom == null) validFrom = LocalDateTime.now();
    }
}
