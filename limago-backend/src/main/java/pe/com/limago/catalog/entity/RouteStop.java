package pe.com.limago.catalog.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "route_stops", schema = "limago")
public class RouteStop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id", nullable = false)
    private Route route;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stop_id", nullable = false)
    private Stop stop;

    @Column(nullable = false)
    private Integer stopOrder;

    @Column(nullable = false)
    private String direction = "OUTBOUND";

    private BigDecimal distanceFromOriginKm;
    private Integer averageTimeFromOriginMin;

    @Column(nullable = false)
    private String status = "ACTIVE";
}
