package pe.com.limago.catalog.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.Point;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "routes", schema = "limago")
public class Route {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "operator_id")
    private TransportOperator operator;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    private String originName;
    private String destinationName;

    private BigDecimal originLatitude;
    private BigDecimal originLongitude;
    private BigDecimal destinationLatitude;
    private BigDecimal destinationLongitude;

    @Column(columnDefinition = "geometry(Point,4326)")
    private Point originGeom;

    @Column(columnDefinition = "geometry(Point,4326)")
    private Point destinationGeom;

    @Column(columnDefinition = "geometry(LineString,4326)")
    private LineString routeGeom;

    @Column(columnDefinition = "jsonb")
    private String routeGeojson;

    @Column(nullable = false)
    private String routeType = "BUS";

    private BigDecimal estimatedDistanceKm;
    private Integer baseEtaMinutes;

    @Column(nullable = false)
    private String status = "ACTIVE";

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
