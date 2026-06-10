package pe.com.limago.datalake.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "datalake_files", schema = "limago")
public class DataLakeFile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String zone;

    @Column(nullable = false)
    private String datasetName;

    @Column(nullable = false)
    private String filePath;

    @Column(nullable = false)
    private String fileFormat;

    private Integer recordsCount = 0;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false)
    private String status = "CREATED";

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
