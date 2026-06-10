package pe.com.limago.operations.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import pe.com.limago.catalog.entity.Route;
import pe.com.limago.catalog.entity.TransportOperator;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "vehicles", schema = "limago")
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "operator_id")
    private TransportOperator operator;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id")
    private Route route;

    @Column(nullable = false, unique = true)
    private String plateNumber;

    @Column(unique = true)
    private String vehicleCode;

    private Integer capacity;

    @Column(nullable = false)
    private String vehicleType = "BUS";

    @Column(nullable = false)
    private String status = "ACTIVE";

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
