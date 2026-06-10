package pe.com.limago.operations.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import pe.com.limago.catalog.entity.Stop;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "stop_status", schema = "limago")
public class StopStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stop_id", nullable = false, unique = true)
    private Stop stop;

    @Column(nullable = false)
    private String status = "NORMAL";

    @Column(nullable = false)
    private String demandLevel = "LOW";

    private Integer estimatedWaitMin;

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
