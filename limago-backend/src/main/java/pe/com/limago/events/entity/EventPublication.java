package pe.com.limago.events.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "event_publications", schema = "limago")
public class EventPublication {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private OperationalEvent event;

    @Column(nullable = false)
    private String topicName;

    private String messageKey;

    @Column(nullable = false, updatable = false)
    private LocalDateTime publishedAt = LocalDateTime.now();

    @Column(nullable = false)
    private String status = "PUBLISHED";

    private String errorMessage;

    @PrePersist
    protected void onCreate() {
        publishedAt = LocalDateTime.now();
        if (status == null) {
            status = "PUBLISHED";
        }
    }
}
