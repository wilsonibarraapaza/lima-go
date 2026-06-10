package pe.com.limago.catalog.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.locationtech.jts.geom.MultiPolygon;

@Getter
@Setter
@Entity
@Table(name = "districts", schema = "limago")
public class District {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String ubigeo;

    @Column(nullable = false)
    private String name;

    private String province = "Lima";
    private String region = "Lima";

    @Column(name = "boundary_geom", columnDefinition = "geometry(MultiPolygon, 4326)")
    private MultiPolygon boundaryGeom;

    @Column(name = "boundary_geojson", columnDefinition = "jsonb")
    private String boundaryGeojson;

    @Column(nullable = false)
    private String status = "ACTIVE";
}
