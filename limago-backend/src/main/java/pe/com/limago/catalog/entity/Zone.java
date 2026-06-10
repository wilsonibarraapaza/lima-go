package pe.com.limago.catalog.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.locationtech.jts.geom.MultiPolygon;
import org.locationtech.jts.geom.Point;

@Getter
@Setter
@Entity
@Table(name = "zones", schema = "limago")
public class Zone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String zoneType = "OPERATIONAL_ZONE";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "district_id")
    private District district;

    @Column(name = "boundary_geom", columnDefinition = "geometry(MultiPolygon, 4326)")
    private MultiPolygon boundaryGeom;

    @Column(name = "center_geom", columnDefinition = "geometry(Point, 4326)")
    private Point centerGeom;

    @Column(name = "boundary_geojson", columnDefinition = "jsonb")
    private String boundaryGeojson;

    @Column(nullable = false)
    private String status = "ACTIVE";
}
