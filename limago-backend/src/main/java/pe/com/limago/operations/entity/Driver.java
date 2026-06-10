package pe.com.limago.operations.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import pe.com.limago.catalog.entity.TransportOperator;
import pe.com.limago.security.entity.User;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "drivers", schema = "limago")
public class Driver {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    private String licenseNumber;
    private String licenseCategory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "operator_id")
    private TransportOperator operator;

    @Column(nullable = false)
    private String status = "ACTIVE";

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
