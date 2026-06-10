package pe.com.limago.events.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "event_processing_logs", schema = "limago")
public class EventProcessingLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private OperationalEvent event;

    @Column(nullable = false)
    private String consumerName;

    @Column(nullable = false)
    private String processingStatus;

    @Column(nullable = false, updatable = false)
    private LocalDateTime startedAt = LocalDateTime.now();

    private LocalDateTime finishedAt;

    private String errorMessage;

    @PrePersist
    protected void onCreate() {
        startedAt = LocalDateTime.now();
    }
}
