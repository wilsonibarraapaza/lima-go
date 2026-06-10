package pe.com.limago.observability.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import pe.com.limago.security.entity.User;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "api_request_logs", schema = "limago")
public class ApiRequestLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "channel_id")
    private Long channelId;

    @Column(nullable = false)
    private String method;

    @Column(nullable = false)
    private String path;

    private Integer statusCode;

    private Integer latencyMs;

    private String ipAddress;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
