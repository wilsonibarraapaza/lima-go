# Plan de Implementación Backend — Lima Go!

**Proyecto:** Lima Go! — Plataforma inteligente de movilidad urbana  
**Componente:** Backend REST API  
**Stack definido:** Java 21, Spring Boot 3.x, Maven, PostgreSQL + PostGIS, Spring Security JWT, Spring Data JPA, Hibernate Spatial  
**Base de datos:** `limago_db`  
**Schema:** `limago`  
**Modelo físico:** `limago_modelo_fisico_postgres.sql`  
**Diccionario:** `LimaGo_Diccionario_Modelo_Fisico.docx`  
**Estrategia de implementación:** Monolito modular preparado para evolucionar a microservicios.

---

## 1. Objetivo del backend

El backend de **Lima Go!** debe soportar la arquitectura objetivo definida para la hackatón y para una futura versión productiva. La implementación debe permitir:

1. Autenticación y autorización mediante **JWT**.
2. Exposición de APIs REST para App, Web, USSD simulado, panel administrativo, panel operativo y sistemas externos.
3. Administración de catálogos geoespaciales: rutas, paraderos, distritos, zonas y operadores.
4. Procesamiento de eventos operativos: GPS, consultas de ruta, reportes ciudadanos, alertas, pagos simulados y cambios de estado.
5. Soporte de información geoespacial mediante **PostgreSQL + PostGIS**.
6. Simulación del procesamiento operacional en tiempo real.
7. Mantenimiento de estado operacional: rutas, paraderos, vehículos, congestión, ocupación y ETA.
8. Servicio de consulta rápida para rutas, ETA, alertas y recomendaciones.
9. Simulación de Feature Store Online.
10. Simulación de Data Lake, ETL y datasets offline.
11. Simulación de entrenamiento, versionamiento y despliegue de modelos ML.
12. Observabilidad básica: logs de APIs, auditoría, salud de servicios y dashboard operativo.

---

## 2. Enfoque arquitectónico

Para la hackatón se implementará un **monolito modular**. No se implementarán microservicios separados todavía. El monolito estará organizado por dominios internos, lo que permitirá avanzar rápido y mantener la arquitectura preparada para una futura separación en servicios.

```text
Monolito modular Spring Boot
        ↓
Módulos internos por dominio
        ↓
APIs REST por módulo
        ↓
PostgreSQL/PostGIS como base transaccional
        ↓
Eventos persistidos en operational_events
        ↓
Procesamiento operacional simulado
        ↓
Feature Store Online simulado
        ↓
ML y Data Lake simulados
```

Cada módulo debe tener, como mínimo:

```text
entity
repository
service
controller
dto
mapper
```

---

## 3. Estructura base del proyecto

**Nombre:** `limago-backend`  
**Paquete base:** `pe.com.limago`

```text
limago-backend
├── pom.xml
├── README.md
└── src
    ├── main
    │   ├── java
    │   │   └── pe/com/limago
    │   │       ├── LimaGoBackendApplication.java
    │   │       ├── common
    │   │       ├── config
    │   │       ├── security
    │   │       ├── users
    │   │       ├── channels
    │   │       ├── catalog
    │   │       ├── operations
    │   │       ├── events
    │   │       ├── realtime
    │   │       ├── features
    │   │       ├── queries
    │   │       ├── reports
    │   │       ├── ml
    │   │       ├── datalake
    │   │       ├── admin
    │   │       └── observability
    │   └── resources
    │       ├── application.yml
    │       ├── application-dev.yml
    │       └── application-prod.yml
    └── test
        └── java
```

---

## 4. Dependencias Maven

El proyecto debe usar **Java 21** y **Spring Boot 3.x**.

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">

    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.3.5</version>
        <relativePath/>
    </parent>

    <groupId>pe.com.limago</groupId>
    <artifactId>limago-backend</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>limago-backend</name>

    <properties>
        <java.version>21</java.version>
        <jjwt.version>0.12.6</jjwt.version>
        <springdoc.version>2.6.0</springdoc.version>
        <jts.version>1.19.0</jts.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>

        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <scope>runtime</scope>
        </dependency>

        <dependency>
            <groupId>org.hibernate.orm</groupId>
            <artifactId>hibernate-spatial</artifactId>
        </dependency>

        <dependency>
            <groupId>org.locationtech.jts</groupId>
            <artifactId>jts-core</artifactId>
            <version>${jts.version}</version>
        </dependency>

        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-api</artifactId>
            <version>${jjwt.version}</version>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <version>${jjwt.version}</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <version>${jjwt.version}</version>
            <scope>runtime</scope>
        </dependency>

        <dependency>
            <groupId>org.springdoc</groupId>
            <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
            <version>${springdoc.version}</version>
        </dependency>

        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>

        <dependency>
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <configuration>
                    <release>21</release>
                </configuration>
            </plugin>

            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

---

## 5. Configuración de aplicación

### `application.yml`

```yaml
server:
  port: 8080
  servlet:
    context-path: /

spring:
  application:
    name: limago-backend

  profiles:
    active: dev

  jackson:
    time-zone: UTC
    serialization:
      write-dates-as-timestamps: false

springdoc:
  swagger-ui:
    path: /swagger-ui.html
  api-docs:
    path: /v3/api-docs

security:
  jwt:
    secret: cambiar_este_valor_por_uno_seguro_de_256_bits
    expiration-minutes: 120
```

### `application-dev.yml`

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/limago_db
    username: postgres
    password: postgres
    driver-class-name: org.postgresql.Driver

  jpa:
    hibernate:
      ddl-auto: validate
    properties:
      hibernate:
        default_schema: limago
        format_sql: true
        jdbc:
          time_zone: UTC
    show-sql: true
    open-in-view: false

logging:
  level:
    org.hibernate.SQL: DEBUG
    org.hibernate.orm.jdbc.bind: TRACE
    pe.com.limago: DEBUG
```

**Importante:** como la base ya fue creada con script SQL, se debe usar `ddl-auto: validate`. No usar inicialmente `create` ni `update`.

---

## 6. Consideraciones PostgreSQL + PostGIS

La base debe tener las extensiones:

```sql
CREATE EXTENSION IF NOT EXISTS postgis;
CREATE EXTENSION IF NOT EXISTS pgcrypto;
```

Regla del proyecto:

```text
Todo elemento que aparece en el mapa debe tener campo geom.
```

### Entidades geoespaciales principales

| Tabla | Campo | Tipo |
|---|---|---|
| `districts` | `boundary_geom` | `geometry(MultiPolygon, 4326)` |
| `zones` | `boundary_geom` | `geometry(MultiPolygon, 4326)` |
| `zones` | `center_geom` | `geometry(Point, 4326)` |
| `routes` | `origin_geom` | `geometry(Point, 4326)` |
| `routes` | `destination_geom` | `geometry(Point, 4326)` |
| `routes` | `route_geom` | `geometry(LineString, 4326)` |
| `stops` | `geom` | `geometry(Point, 4326)` |
| `vehicle_locations` | `geom` | `geometry(Point, 4326)` |
| `citizen_reports` | `geom` | `geometry(Point, 4326)` |
| `incidents` | `geom` | `geometry(Point, 4326)` |
| `incidents` | `affected_area_geom` | `geometry(Polygon, 4326)` |
| `operational_events` | `geom` | `geometry(Point, 4326)` |
| `route_searches` | `origin_geom`, `destination_geom` | `geometry(Point, 4326)` |
| `eta_predictions` | `origin_geom`, `destination_geom` | `geometry(Point, 4326)` |

PostGIS usa:

```text
POINT(longitude latitude)
```

No usar `POINT(latitude longitude)`.

### Utilidad Java para puntos geoespaciales

```java
package pe.com.limago.common.util;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;

public class GeoUtils {

    private static final int SRID = 4326;
    private static final GeometryFactory GEOMETRY_FACTORY =
            new GeometryFactory(new PrecisionModel(), SRID);

    private GeoUtils() {
    }

    public static Point createPoint(Double latitude, Double longitude) {
        if (latitude == null || longitude == null) {
            return null;
        }

        Point point = GEOMETRY_FACTORY.createPoint(new Coordinate(longitude, latitude));
        point.setSRID(SRID);
        return point;
    }
}
```

### Query nativa para paraderos cercanos

```java
@Query(value = """
    SELECT *
    FROM limago.stops s
    WHERE ST_DWithin(
        s.geom::geography,
        ST_SetSRID(ST_MakePoint(:lon, :lat), 4326)::geography,
        :radiusMeters
    )
    ORDER BY ST_Distance(
        s.geom::geography,
        ST_SetSRID(ST_MakePoint(:lon, :lat), 4326)::geography
    )
    """, nativeQuery = true)
List<Stop> findNearbyStops(
    @Param("lat") double lat,
    @Param("lon") double lon,
    @Param("radiusMeters") double radiusMeters
);
```

---

## 7. Módulos funcionales

### 7.1. `common`

Responsabilidad: componentes transversales.

```text
common
├── dto
│   ├── ApiResponse.java
│   ├── ErrorResponse.java
│   └── PageResponse.java
├── exception
│   ├── BusinessException.java
│   ├── ResourceNotFoundException.java
│   └── GlobalExceptionHandler.java
├── util
│   ├── GeoUtils.java
│   ├── DateUtils.java
│   └── JsonUtils.java
└── mapper
```

Clases sugeridas:

```java
public record ApiResponse<T>(
    boolean success,
    String message,
    T data
) {}
```

```java
public record ErrorResponse(
    String code,
    String message,
    String path,
    String timestamp
) {}
```

Criterios:

- Todas las respuestas de APIs deben usar una estructura consistente.
- Los errores deben manejarse mediante `GlobalExceptionHandler`.
- La utilidad geoespacial debe centralizar la creación de `Point`.

---

### 7.2. `config`

Responsabilidad: configuraciones técnicas.

```text
config
├── CorsConfig.java
├── OpenApiConfig.java
├── JpaConfig.java
└── JacksonConfig.java
```

CORS sugerido para desarrollo:

```java
@Configuration
public class CorsConfig {

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                    .allowedOrigins("http://localhost:5173", "http://localhost:3000")
                    .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
                    .allowedHeaders("*")
                    .allowCredentials(true);
            }
        };
    }
}
```

---

### 7.3. `security`

Responsabilidad: autenticación, autorización, JWT y sesiones.

Tablas:

```text
users
roles
user_roles
permissions
role_permissions
auth_sessions
```

Estructura:

```text
security
├── controller
│   └── AuthController.java
├── dto
│   ├── LoginRequest.java
│   ├── RegisterRequest.java
│   ├── AuthResponse.java
│   └── MeResponse.java
├── entity
│   ├── User.java
│   ├── Role.java
│   ├── UserRole.java
│   └── AuthSession.java
├── repository
│   ├── UserRepository.java
│   ├── RoleRepository.java
│   └── AuthSessionRepository.java
├── service
│   ├── AuthService.java
│   ├── JwtService.java
│   └── CustomUserDetailsService.java
└── filter
    └── JwtAuthenticationFilter.java
```

Endpoints:

| Método | Endpoint | Descripción | Seguridad |
|---|---|---|---|
| `POST` | `/api/auth/register` | Registrar usuario | Público |
| `POST` | `/api/auth/login` | Login y emisión JWT | Público |
| `GET` | `/api/auth/me` | Datos del usuario autenticado | JWT |
| `POST` | `/api/auth/logout` | Revocar sesión/token | JWT |

DTOs mínimos:

```java
public record LoginRequest(
    @NotBlank String email,
    @NotBlank String password
) {}
```

```java
public record RegisterRequest(
    String documentType,
    String documentNumber,
    @NotBlank String firstName,
    String lastName,
    @Email String email,
    String phone,
    @NotBlank String password,
    String userType
) {}
```

```java
public record AuthResponse(
    String token,
    String tokenType,
    Long expiresInMinutes,
    UserSummary user
) {}
```

Criterios de aceptación:

- Se puede registrar usuario.
- Se puede iniciar sesión.
- Login devuelve JWT.
- Endpoints protegidos rechazan solicitudes sin token.
- Swagger permite probar endpoints con Bearer Token.

---

### 7.4. `channels`

Responsabilidad: canales de acceso y USSD simulado.

Tablas:

```text
access_channels
client_devices
ussd_sessions
```

Endpoints:

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/channels` | Listar canales activos |
| `POST` | `/api/devices` | Registrar dispositivo |
| `GET` | `/api/devices/me` | Listar dispositivos del usuario |
| `POST` | `/api/ussd/session` | Simular interacción USSD |
| `GET` | `/api/ussd/sessions/{id}` | Consultar sesión USSD |

Request USSD:

```json
{
  "phone": "999888777",
  "text": "1*ATE*SAN ISIDRO"
}
```

Response USSD:

```json
{
  "message": "Ruta recomendada: Ruta 201. ETA: 52 min. Congestión: media."
}
```

Criterios:

- USSD queda simulado sin necesidad de integrarse a un gateway real.
- La sesión queda registrada en `ussd_sessions`.
- Si se consulta ruta por USSD, debe registrar evento `route_search_requested`.

---

### 7.5. `catalog`

Responsabilidad: catálogo geoespacial y operacional.

Tablas:

```text
districts
zones
transport_operators
routes
stops
route_stops
```

Estructura:

```text
catalog
├── controller
│   ├── DistrictController.java
│   ├── ZoneController.java
│   ├── TransportOperatorController.java
│   ├── RouteController.java
│   └── StopController.java
├── entity
│   ├── District.java
│   ├── Zone.java
│   ├── TransportOperator.java
│   ├── Route.java
│   ├── Stop.java
│   └── RouteStop.java
├── repository
├── service
├── dto
└── mapper
```

#### Entidad `Stop`

```java
@Entity
@Table(name = "stops", schema = "limago")
public class Stop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;
    private String name;
    private String description;

    private BigDecimal latitude;
    private BigDecimal longitude;

    @Column(columnDefinition = "geometry(Point,4326)")
    private Point geom;

    private String address;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "district_id")
    private District district;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "zone_id")
    private Zone zone;

    private String stopType;
    private String status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

#### Entidad `Route`

```java
@Entity
@Table(name = "routes", schema = "limago")
public class Route {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;
    private String name;

    private String originName;
    private String destinationName;

    private BigDecimal originLatitude;
    private BigDecimal originLongitude;
    private BigDecimal destinationLatitude;
    private BigDecimal destinationLongitude;

    @Column(columnDefinition = "geometry(Point,4326)")
    private Point originGeom;

    @Column(columnDefinition = "geometry(Point,4326)")
    private Point destinationGeom;

    @Column(columnDefinition = "geometry(LineString,4326)")
    private LineString routeGeom;

    @Column(columnDefinition = "jsonb")
    private String routeGeojson;

    private String routeType;
    private BigDecimal estimatedDistanceKm;
    private Integer baseEtaMinutes;
    private String status;
}
```

Endpoints:

#### Distritos

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/districts` | Listar distritos |
| `GET` | `/api/districts/{id}` | Obtener distrito |
| `POST` | `/api/districts` | Crear distrito |
| `PUT` | `/api/districts/{id}` | Actualizar distrito |

#### Zonas

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/zones` | Listar zonas |
| `GET` | `/api/zones/{id}` | Obtener zona |
| `POST` | `/api/zones` | Crear zona |
| `PUT` | `/api/zones/{id}` | Actualizar zona |
| `GET` | `/api/zones/by-district/{districtId}` | Zonas por distrito |

#### Rutas

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/routes` | Listar rutas |
| `GET` | `/api/routes/{id}` | Obtener ruta |
| `POST` | `/api/routes` | Crear ruta |
| `PUT` | `/api/routes/{id}` | Actualizar ruta |
| `GET` | `/api/routes/{id}/stops` | Paraderos de una ruta |
| `POST` | `/api/routes/{id}/stops` | Asignar paraderos a ruta |

#### Paraderos

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/stops` | Listar paraderos |
| `GET` | `/api/stops/{id}` | Obtener paradero |
| `POST` | `/api/stops` | Crear paradero |
| `PUT` | `/api/stops/{id}` | Actualizar paradero |
| `GET` | `/api/stops/nearby` | Buscar paraderos cercanos |

Ejemplo:

```http
GET /api/stops/nearby?lat=-12.0500&lon=-77.0400&radiusMeters=500
Authorization: Bearer <token>
```

Criterios:

- Crear rutas con origen y destino.
- Crear paraderos con `lat`, `lon` y `geom`.
- Asociar paraderos a rutas con orden y sentido.
- Consultar paraderos cercanos con PostGIS.
- Listar rutas con sus paraderos.

---

### 7.6. `operations`

Responsabilidad: vehículos, conductores, viajes, GPS y estado operacional.

Tablas:

```text
vehicles
drivers
vehicle_assignments
trips
vehicle_locations
route_status
stop_status
```

Endpoints:

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/vehicles` | Listar vehículos |
| `POST` | `/api/vehicles` | Crear vehículo |
| `GET` | `/api/vehicles/{id}` | Obtener vehículo |
| `PUT` | `/api/vehicles/{id}` | Actualizar vehículo |
| `GET` | `/api/vehicles/active` | Vehículos activos |
| `GET` | `/api/drivers` | Listar conductores |
| `POST` | `/api/drivers` | Crear conductor |
| `POST` | `/api/vehicle-assignments` | Asignar vehículo-conductor-ruta |
| `GET` | `/api/vehicle-assignments/active` | Asignaciones activas |
| `POST` | `/api/trips/start` | Iniciar viaje |
| `POST` | `/api/trips/{id}/finish` | Finalizar viaje |
| `GET` | `/api/trips/active` | Viajes activos |
| `POST` | `/api/vehicle-locations` | Registrar ubicación GPS |
| `GET` | `/api/vehicle-locations/latest` | Última ubicación por vehículo |
| `GET` | `/api/vehicle-locations/by-route/{routeId}` | Ubicaciones por ruta |

Request GPS:

```json
{
  "vehicleId": 1,
  "routeId": 1,
  "latitude": -12.0500,
  "longitude": -77.0400,
  "speedKmh": 22.5,
  "heading": 90,
  "occupancyLevel": "MEDIUM",
  "recordedAt": "2026-06-09T20:30:00"
}
```

Flujo GPS:

1. Construir `geom`.
2. Guardar en `vehicle_locations`.
3. Crear evento `vehicle_location_updated`.
4. Crear registro en `event_publications`.
5. Procesar evento.
6. Actualizar `route_status`.
7. Actualizar `online_features`.
8. Generar alerta si aplica.

Criterios:

- Registrar ubicación GPS.
- GPS genera evento.
- Evento actualiza estado de ruta.
- Evento actualiza Feature Store Online.
- Dashboard puede visualizar actividad.

---

### 7.7. `events`

Responsabilidad: registrar, publicar y procesar eventos operativos.

Tablas:

```text
event_types
operational_events
event_publications
event_processing_logs
```

Eventos iniciales:

```text
vehicle_location_updated
route_search_requested
eta_calculated
alert_generated
citizen_report_submitted
payment_confirmed
route_status_changed
```

Endpoints:

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/events` | Listar eventos |
| `GET` | `/api/events/{id}` | Obtener evento |
| `GET` | `/api/events/by-correlation/{correlationId}` | Trazabilidad |
| `POST` | `/api/events/manual` | Crear evento manual para pruebas |
| `GET` | `/api/events/types` | Listar tipos de evento |

Servicios:

```text
EventService
EventPublisherService
EventProcessingService
```

Para MVP:

- `operational_events` será la persistencia de eventos.
- `event_publications` simulará publicación al bus.
- `event_processing_logs` registrará consumidores simulados.
- Redis Streams o Kafka quedan como mejoras posteriores.

Criterios:

- Cada operación importante genera evento.
- Evento queda persistido.
- Se registra publicación.
- Se registra procesamiento.
- Se consulta trazabilidad por `correlationId`.

---

### 7.8. `realtime`

Responsabilidad: simular procesamiento operacional en tiempo real.

Tablas usadas:

```text
operational_events
route_status
stop_status
eta_predictions
online_features
alerts
```

Flujo:

```text
Evento GPS
→ Procesamiento operacional
→ Actualiza route_status
→ Actualiza stop_status si aplica
→ Calcula congestión
→ Calcula ETA
→ Actualiza features online
→ Genera alerta si corresponde
```

Servicio sugerido:

```text
RealtimeProcessingService
```

Métodos:

```java
void processVehicleLocationEvent(OperationalEvent event);
void processRouteSearchEvent(OperationalEvent event);
void processCitizenReportEvent(OperationalEvent event);
void updateRouteStatus(Long routeId);
void updateOnlineFeatures(Long routeId);
void evaluateAlerts(Long routeId);
```

Reglas iniciales:

```text
speed_kmh >= 25             → congestion LOW
speed_kmh >= 12 y < 25      → congestion MEDIUM
speed_kmh < 12              → congestion HIGH
congestion HIGH             → generar alerta CONGESTION
```

ETA simple:

```text
eta = distancia_km / velocidad_promedio * 60
```

Si no hay velocidad:

```text
usar base_eta_minutes de routes
```

Criterios:

- GPS actualiza estado de ruta.
- Sistema calcula ETA.
- Sistema genera alerta por congestión alta.
- Se actualiza Feature Store Online.
- Se registra procesamiento.

---

### 7.9. `features`

Responsabilidad: Feature Store Online simulado.

Tablas:

```text
feature_definitions
online_features
```

Endpoints:

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/features/definitions` | Listar definiciones |
| `POST` | `/api/features/definitions` | Crear definición |
| `GET` | `/api/features/online` | Listar features online |
| `GET` | `/api/features/online/{entityType}/{entityId}` | Features por entidad |
| `PUT` | `/api/features/online` | Crear o actualizar feature |

Features iniciales:

```text
route:1:avg_speed_5min
route:1:congestion_level
route:1:current_eta_minutes
route:1:active_vehicles_count
stop:2:demand_level
zone:ATE:search_count_15min
```

Criterios:

- Procesamiento operacional actualiza features.
- Consulta rápida puede leer features.
- ML simulado puede usar features.

---

### 7.10. `queries`

Responsabilidad: consulta rápida, ETA y recomendaciones.

Tablas:

```text
route_searches
route_recommendations
route_status
stop_status
eta_predictions
online_features
alerts
routes
stops
```

Endpoints:

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/quick/routes/recommend` | Recomendar ruta |
| `GET` | `/api/quick/eta` | Consultar ETA |
| `GET` | `/api/quick/route-status/{routeId}` | Estado rápido de ruta |
| `GET` | `/api/quick/stop-status/{stopId}` | Estado rápido de paradero |
| `GET` | `/api/quick/alerts` | Alertas rápidas por zona/ruta |
| `GET` | `/api/routes/searches/me` | Historial de búsquedas |

Flujo:

```text
1. Usuario consulta origen-destino.
2. Backend registra route_searches.
3. Backend crea evento route_search_requested.
4. Backend consulta rutas disponibles.
5. Backend consulta route_status.
6. Backend consulta online_features.
7. Backend llama a ML simulado o calcula ETA.
8. Backend guarda eta_predictions.
9. Backend guarda route_recommendations.
10. Backend responde recomendación.
```

Response ejemplo:

```json
{
  "routeSearchId": "uuid",
  "recommendations": [
    {
      "routeId": 1,
      "routeCode": "R201",
      "routeName": "Ate - San Isidro",
      "etaMinutes": 48,
      "congestionLevel": "MEDIUM",
      "occupancyLevel": "LOW",
      "transfersCount": 1,
      "recommendationText": "Ruta recomendada por menor tiempo y congestión moderada.",
      "modelVersion": "ETA_MODEL_v1"
    }
  ]
}
```

Criterios:

- Consulta responde rápido.
- Se registra búsqueda.
- Se registra evento.
- Se guarda recomendación.
- Se guarda predicción ETA.

---

### 7.11. `reports`

Responsabilidad: reportes ciudadanos, incidencias y alertas.

Tablas:

```text
citizen_reports
incidents
alerts
alert_recipients
operational_events
```

Endpoints:

| Método | Endpoint | Descripción |
|---|---|---|
| `POST` | `/api/reports` | Crear reporte ciudadano |
| `GET` | `/api/reports` | Listar reportes |
| `GET` | `/api/reports/{id}` | Obtener reporte |
| `PUT` | `/api/reports/{id}/validate` | Validar reporte |
| `PUT` | `/api/reports/{id}/reject` | Rechazar reporte |
| `GET` | `/api/incidents` | Listar incidencias |
| `POST` | `/api/incidents` | Crear incidencia |
| `PUT` | `/api/incidents/{id}/resolve` | Resolver incidencia |
| `GET` | `/api/alerts` | Listar alertas |
| `GET` | `/api/alerts/active` | Alertas activas |
| `POST` | `/api/alerts` | Crear alerta manual |
| `PUT` | `/api/alerts/{id}/expire` | Expirar alerta |

Flujo:

```text
Usuario reporta congestión
→ citizen_reports
→ operational_events
→ si se valida, se crea incident
→ se genera alert
→ aparece en consulta rápida y dashboard
```

Criterios:

- Usuario registra reporte.
- Reporte genera evento.
- Reporte puede validarse.
- Incidencia puede generar alerta.
- Alertas activas se consultan desde app.

---

### 7.12. `ml`

Responsabilidad: modelos, versiones, despliegues, inferencia y entrenamiento simulado.

Tablas:

```text
ml_models
model_versions
model_training_runs
model_deployments
ml_inference_requests
eta_predictions
offline_feature_datasets
```

Endpoints:

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/ml/models` | Listar modelos |
| `GET` | `/api/ml/models/{id}/versions` | Versiones de modelo |
| `GET` | `/api/ml/deployments/active` | Modelos activos |
| `POST` | `/api/ml/inference/eta` | Inferencia ETA |
| `GET` | `/api/ml/inference-requests` | Trazabilidad de inferencias |
| `POST` | `/api/ml/training-runs/simulate` | Simular entrenamiento |
| `GET` | `/api/ml/training-runs` | Listar entrenamientos |

Request inferencia:

```json
{
  "routeId": 1,
  "stopId": 2,
  "distanceKm": 12.5,
  "avgSpeedKmh": 18.0,
  "congestionLevel": "MEDIUM",
  "occupancyLevel": "LOW",
  "hour": 8,
  "dayOfWeek": 2
}
```

Response inferencia:

```json
{
  "etaMinutes": 42,
  "confidence": 0.86,
  "modelVersion": "ETA_MODEL_v1",
  "source": "ML_SIMULATED"
}
```

Fórmula inicial:

```text
baseEta = distanceKm / max(avgSpeedKmh, 5) * 60

Si congestionLevel = HIGH     → baseEta * 1.35
Si congestionLevel = MEDIUM   → baseEta * 1.15
Si congestionLevel = LOW      → baseEta * 1.00

Si occupancyLevel = HIGH      → + 5 minutos
Si hora punta                 → * 1.20
```

Simulación de entrenamiento:

```http
POST /api/ml/training-runs/simulate
```

Debe:

1. Buscar o crear dataset offline.
2. Crear `model_training_runs`.
3. Crear nueva `model_versions`.
4. Guardar métricas simuladas.
5. Opcionalmente marcar versión como `PRODUCTION`.

Métricas ejemplo:

```json
{
  "mae": 5.8,
  "rmse": 8.2,
  "r2": 0.84
}
```

Criterios:

- Listar modelos.
- Simular inferencia ETA.
- Registrar inferencia.
- Simular entrenamiento.
- Ver versión activa.

---

### 7.13. `datalake`

Responsabilidad: Data Lake simulado, ETL y datasets offline.

Tablas:

```text
datalake_files
etl_jobs
offline_feature_datasets
operational_events
```

Endpoints:

| Método | Endpoint | Descripción |
|---|---|---|
| `POST` | `/api/datalake/export-events` | Exportar eventos a Data Lake simulado |
| `GET` | `/api/datalake/files` | Listar archivos generados |
| `POST` | `/api/etl/jobs/simulate` | Simular procesamiento ETL |
| `GET` | `/api/etl/jobs` | Listar jobs |
| `POST` | `/api/offline-datasets/generate` | Generar dataset para entrenamiento |
| `GET` | `/api/offline-datasets` | Listar datasets |

Flujo:

```text
operational_events
→ export-events
→ datalake_files RAW
→ etl job simulate
→ datalake_files REFINED
→ offline_feature_datasets
→ model_training_runs
```

Carpetas sugeridas:

```text
data-lake/
├── raw/
│   ├── operational_events/
│   ├── gps_events/
│   └── route_search_events/
├── refined/
│   ├── route_metrics/
│   └── eta_training_dataset/
└── curated/
    └── model_training/
```

Criterios:

- Exportar eventos.
- Registrar archivo en `datalake_files`.
- Simular ETL.
- Generar dataset offline.

---

### 7.14. `admin`

Responsabilidad: panel administrativo y configuración.

Tablas:

```text
system_parameters
business_rules
users
roles
routes
stops
alerts
```

Endpoints:

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/admin/parameters` | Listar parámetros |
| `PUT` | `/api/admin/parameters/{id}` | Actualizar parámetro |
| `GET` | `/api/admin/business-rules` | Listar reglas |
| `POST` | `/api/admin/business-rules` | Crear regla |
| `PUT` | `/api/admin/business-rules/{id}` | Actualizar regla |
| `GET` | `/api/admin/users` | Gestión de usuarios |
| `GET` | `/api/admin/routes` | Gestión de rutas |
| `GET` | `/api/admin/alerts` | Gestión de alertas |

Reglas iniciales:

```text
Si congestion_level = HIGH, penalizar ruta.
Si route_status = SUSPENDED, no recomendar ruta.
Si alert.severity = CRITICAL, mostrar alerta prioritaria.
Si stop_status = CLOSED, excluir paradero.
```

---

### 7.15. `observability`

Responsabilidad: auditoría, salud, logs y dashboard.

Tablas:

```text
audit_logs
api_request_logs
service_health_logs
route_status
stop_status
operational_events
alerts
vehicle_locations
ml_inference_requests
```

Endpoints:

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/dashboard/summary` | Resumen operativo |
| `GET` | `/api/dashboard/events` | Últimos eventos |
| `GET` | `/api/dashboard/alerts` | Alertas recientes |
| `GET` | `/api/dashboard/routes-status` | Estado de rutas |
| `GET` | `/api/observability/api-logs` | Logs de APIs |
| `GET` | `/api/observability/health` | Salud de servicios |
| `GET` | `/api/audit-logs` | Auditoría |

Response ejemplo:

```json
{
  "activeRoutes": 12,
  "activeVehicles": 35,
  "activeAlerts": 4,
  "eventsToday": 1250,
  "highCongestionRoutes": 3,
  "modelInProduction": "ETA_MODEL_v1"
}
```

---

## 8. Endpoints mínimos para la hackatón

```http
POST /api/auth/register
POST /api/auth/login
GET  /api/auth/me

GET  /api/routes
POST /api/routes
GET  /api/routes/{id}
GET  /api/routes/{id}/stops

GET  /api/stops
POST /api/stops
GET  /api/stops/nearby

POST /api/vehicle-locations
GET  /api/route-status
GET  /api/route-status/{routeId}

GET  /api/quick/routes/recommend
GET  /api/quick/eta

POST /api/reports
GET  /api/alerts/active

GET  /api/events
GET  /api/dashboard/summary

POST /api/ml/inference/eta
POST /api/datalake/export-events
POST /api/ml/training-runs/simulate
```

---

## 9. Orden de implementación

### Sprint 1 — Base técnica y seguridad

Tareas:

1. Crear proyecto Maven.
2. Configurar Java 21.
3. Agregar dependencias.
4. Crear `application.yml`.
5. Validar conexión con PostgreSQL.
6. Configurar `ddl-auto: validate`.
7. Crear módulos `common`, `config`, `security`.
8. Implementar `User`, `Role`, `UserRole`, `AuthSession`.
9. Crear repositories.
10. Implementar `JwtService`.
11. Implementar `AuthService`.
12. Implementar `SecurityConfig`.
13. Implementar `JwtAuthenticationFilter`.
14. Implementar `AuthController`.
15. Configurar Swagger.

Entregable:

```text
Backend levanta en puerto 8080.
Swagger disponible.
Login devuelve JWT.
Endpoints protegidos validan token.
```

### Sprint 2 — Catálogo geoespacial

Tareas:

1. Implementar `District`, `Zone`, `Route`, `Stop`, `RouteStop`, `TransportOperator`.
2. Implementar repositories.
3. Implementar DTOs.
4. Implementar mappers.
5. Implementar servicios CRUD.
6. Crear `GeoUtils`.
7. Crear endpoint `GET /api/stops/nearby`.
8. Crear query nativa PostGIS.
9. Probar alta de paraderos.
10. Probar alta de rutas.
11. Probar asociación ruta-paraderos.

Entregable:

```text
Se crean rutas y paraderos.
Se consultan paraderos cercanos.
Se listan paraderos de una ruta.
```

### Sprint 3 — Operación GPS y eventos

Tareas:

1. Implementar `Vehicle`, `Driver`, `VehicleAssignment`, `Trip`, `VehicleLocation`.
2. Implementar `EventType`, `OperationalEvent`, `EventPublication`, `EventProcessingLog`.
3. Crear API `POST /api/vehicle-locations`.
4. Crear `EventService`.
5. Crear `EventPublisherService`.
6. Crear `RealtimeProcessingService`.
7. Al guardar GPS, crear evento `vehicle_location_updated`.
8. Registrar publicación simulada.
9. Registrar procesamiento simulado.
10. Actualizar `route_status`.

Entregable:

```text
Backend recibe GPS.
GPS genera evento.
Evento actualiza estado de ruta.
```

### Sprint 4 — Estado operacional, Feature Store y alertas

Tareas:

1. Implementar `RouteStatus`.
2. Implementar `StopStatus`.
3. Implementar `FeatureDefinition`.
4. Implementar `OnlineFeature`.
5. Actualizar `online_features`.
6. Definir reglas simples de congestión.
7. Generar alerta si congestión alta.
8. Crear endpoints de estado operativo.
9. Crear endpoints de features.

Entregable:

```text
Cada GPS actualiza estado y features.
Se generan alertas simples.
```

### Sprint 5 — Consulta rápida

Tareas:

1. Implementar `RouteSearch`.
2. Implementar `RouteRecommendation`.
3. Implementar `EtaPrediction`.
4. Crear `/api/quick/routes/recommend`.
5. Crear `/api/quick/eta`.
6. Registrar evento `route_search_requested`.
7. Consultar `route_status`.
8. Consultar `online_features`.
9. Ejecutar ETA simulado.
10. Guardar recomendación.

Entregable:

```text
Usuario consulta origen-destino.
Backend responde ruta recomendada y ETA.
Consulta genera evento e histórico.
```

### Sprint 6 — Reportes y alertas

Tareas:

1. Implementar `CitizenReport`.
2. Implementar `Incident`.
3. Implementar `Alert`.
4. Implementar `AlertRecipient`.
5. Crear `POST /api/reports`.
6. Crear `GET /api/alerts/active`.
7. Generar evento `citizen_report_submitted`.
8. Crear alerta desde reporte crítico.
9. Validar reporte desde operador.

Entregable:

```text
Usuario reporta incidente.
Sistema genera evento y alerta.
Alerta aparece en consulta rápida.
```

### Sprint 7 — ML simulado

Tareas:

1. Implementar `MlModel`.
2. Implementar `ModelVersion`.
3. Implementar `ModelDeployment`.
4. Implementar `ModelTrainingRun`.
5. Implementar `MlInferenceRequest`.
6. Crear `/api/ml/inference/eta`.
7. Crear fórmula ETA simulada.
8. Registrar request y response.
9. Crear `/api/ml/training-runs/simulate`.
10. Crear versión simulada de modelo.

Entregable:

```text
Backend simula ETA ML.
Registra inferencia.
Simula entrenamiento y versión.
```

### Sprint 8 — Data Lake simulado y ETL

Tareas:

1. Implementar `DatalakeFile`.
2. Implementar `EtlJob`.
3. Implementar `OfflineFeatureDataset`.
4. Crear `/api/datalake/export-events`.
5. Crear `/api/etl/jobs/simulate`.
6. Crear `/api/offline-datasets/generate`.
7. Exportar eventos a JSONL o registrar ruta simulada.
8. Crear dataset offline.

Entregable:

```text
Eventos se exportan a Data Lake simulado.
Se simula ETL.
Se genera dataset offline.
```

### Sprint 9 — Dashboard, administración y observabilidad

Tareas:

1. Implementar `SystemParameter`.
2. Implementar `BusinessRule`.
3. Implementar `AuditLog`.
4. Implementar `ApiRequestLog`.
5. Implementar `ServiceHealthLog`.
6. Crear `/api/dashboard/summary`.
7. Crear `/api/dashboard/events`.
8. Crear `/api/dashboard/alerts`.
9. Crear `/api/admin/business-rules`.
10. Crear `/api/observability/health`.

Entregable:

```text
Dashboard consulta estado operativo.
Admin consulta reglas y parámetros.
Observabilidad básica disponible.
```

---

## 10. Flujo de demostración recomendado

```text
1. Usuario inicia sesión.
2. Usuario consulta ruta desde app.
3. Backend responde ruta recomendada y ETA.
4. Backend registra evento route_search_requested.
5. Simulador GPS envía ubicación.
6. Backend registra vehicle_location_updated.
7. Procesamiento operacional actualiza route_status.
8. Se genera alerta si hay congestión.
9. Dashboard muestra eventos y alertas.
10. Data Lake simulado recibe copia histórica.
11. ML simula inferencia ETA.
12. ML simula entrenamiento y nueva versión.
```

---

## 11. Datos mínimos para demo

### Usuarios

```text
admin@limago.pe
operador@limago.pe
ciudadano@limago.pe
```

### Distritos

```text
Ate
San Isidro
La Molina
Lima Cercado
Miraflores
```

### Zonas

```text
Zona Este
Javier Prado
Centro Financiero
Zona Alta Demanda
```

### Rutas

```text
R001 - Ate a San Isidro
R002 - La Molina a Lima Centro
R003 - Ate a Miraflores
```

### Paraderos

```text
Paradero Ate
Paradero Santa Anita
Paradero Javier Prado
Paradero San Isidro
Paradero Miraflores
```

### Vehículos

```text
BUS-001
BUS-002
BUS-003
```

### Modelos ML

```text
ETA_MODEL
DEMAND_MODEL
ROUTE_RECOMMENDER
ANOMALY_DETECTOR
```

---

## 12. Buenas prácticas

### DTOs

No exponer entidades directamente. Usar:

```text
Request DTO
Response DTO
Mapper
```

### Validación

Usar:

```java
@NotNull
@NotBlank
@Email
@Positive
@DecimalMin
```

### Errores

Centralizar con:

```text
GlobalExceptionHandler
```

### Transacciones

Usar `@Transactional` en servicios que:

- Guardan evento y actualizan estado.
- Registran búsqueda y recomendación.
- Crean reporte y alerta.
- Simulan entrenamiento y versión.

### Seguridad

- `/api/auth/**` público.
- `/swagger-ui/**` público en `dev`.
- Todo lo demás protegido con JWT.
- Endpoints admin solo para `ROLE_ADMIN`.
- Endpoints operativos para `ROLE_OPERATOR` o `ROLE_ADMIN`.

### Geometría

- Siempre construir `geom` desde `latitude` y `longitude`.
- Usar `longitude, latitude` en `Coordinate`.
- Mantener SRID 4326.

### JSONB

Para MVP se puede mapear JSONB como `String`.

```java
@Column(columnDefinition = "jsonb")
private String payload;
```

Luego se puede mejorar usando `JsonNode` o una librería especializada.

---

## 13. Comandos útiles

Ejecutar backend:

```bash
mvn spring-boot:run
```

Compilar:

```bash
mvn clean package
```

Ejecutar JAR:

```bash
java -jar target/limago-backend-0.0.1-SNAPSHOT.jar
```

---

## 14. Checklist técnico

Antes de iniciar APIs:

```text
[ ] PostgreSQL instalado.
[ ] PostGIS instalado.
[ ] Base limago_db creada.
[ ] Script SQL ejecutado correctamente.
[ ] Schema limago existe.
[ ] Tablas creadas.
[ ] SELECT PostGIS_Version() responde.
[ ] SELECT gen_random_uuid() responde.
[ ] Proyecto Spring Boot creado.
[ ] application-dev.yml configurado.
[ ] Backend conecta a base de datos.
[ ] Swagger disponible.
```

Antes de consulta rápida:

```text
[ ] Rutas cargadas.
[ ] Paraderos cargados.
[ ] route_stops cargado.
[ ] Vehículos cargados.
[ ] route_status inicializado.
[ ] stop_status inicializado.
[ ] Modelo ETA simulado disponible.
```

Antes de demo:

```text
[ ] Login funciona.
[ ] JWT funciona.
[ ] Consulta de ruta funciona.
[ ] GPS simulado funciona.
[ ] Eventos se registran.
[ ] Dashboard summary responde.
[ ] Alertas activas responden.
[ ] Data Lake simulado funciona.
[ ] ML training simulate funciona.
```

---

## 15. Priorización

### Obligatorio

```text
Auth JWT
Rutas
Paraderos
Paraderos cercanos
GPS simulado
Eventos
Estado de ruta
Consulta rápida
ETA simulado
Dashboard summary
Reportes
Alertas
```

### Deseable

```text
Feature Store Online
Data Lake simulado
ML training simulate
USSD simulado
Reglas de negocio
Auditoría
```

### Posterior

```text
Redis Streams
Kafka
ML real en Python
MLOps real
Microservicios
AWS
Cognito
MSK
S3
SageMaker
Redshift
```

---

## 16. Resultado esperado del MVP

El backend debe demostrar:

1. **Seguridad:** login JWT.
2. **Mapa:** rutas, paraderos y paraderos cercanos con PostGIS.
3. **Tiempo real simulado:** GPS genera eventos y estado operacional.
4. **Consulta rápida:** ETA y recomendación.
5. **IA simulada:** inferencia ETA y versionamiento.
6. **Histórico:** Data Lake simulado desde eventos.
7. **Operación:** dashboard y alertas.
8. **Administración:** reglas y parámetros básicos.

---

## 17. Secuencias funcionales

### Consulta de ruta

```text
Usuario consulta ruta
    ↓
Spring Security JWT
    ↓
QuickRouteController
    ↓
RouteSearchService registra búsqueda
    ↓
EventService crea route_search_requested
    ↓
QuickRouteService consulta route_status + online_features
    ↓
MLService calcula ETA
    ↓
EtaPredictionService registra predicción
    ↓
RouteRecommendationService guarda recomendación
    ↓
Respuesta a usuario
    ↓
EventProcessingService simula procesamiento
    ↓
DatalakeService puede exportar histórico
```

### GPS

```text
Vehículo envía ubicación GPS
    ↓
VehicleLocationController
    ↓
VehicleLocationService guarda ubicación
    ↓
EventService crea vehicle_location_updated
    ↓
EventPublisherService publica evento simulado
    ↓
RealtimeProcessingService procesa evento
    ↓
RouteStatusService actualiza estado de ruta
    ↓
FeatureService actualiza features online
    ↓
AlertService genera alerta si aplica
    ↓
Dashboard consume estado actualizado
    ↓
DatalakeService puede exportar evento
```

---

## 18. Prompt sugerido para Google Antigravity

```text
Crea un backend Spring Boot 3.x con Java 21 y Maven para el proyecto Lima Go!.

Debe usar PostgreSQL con schema limago, Spring Data JPA, Spring Security JWT, Swagger/OpenAPI, Hibernate Spatial y JTS Geometry para PostGIS.

La base de datos ya existe y fue creada mediante SQL, por lo tanto configura JPA con ddl-auto validate.

Implementa un monolito modular con paquetes:
common, config, security, users, channels, catalog, operations, events, realtime, features, queries, reports, ml, datalake, admin, observability.

Primero implementa:
1. Configuración Maven.
2. application.yml y application-dev.yml.
3. Seguridad JWT.
4. AuthController con login/register/me.
5. Entidades User, Role, UserRole, AuthSession.
6. Módulo catalog con District, Zone, Route, Stop, RouteStop.
7. Hibernate Spatial para campos geometry.
8. GeoUtils para crear Point usando Coordinate(longitude, latitude) con SRID 4326.
9. StopRepository con consulta nativa PostGIS para buscar paraderos cercanos.
10. StopController con GET /api/stops/nearby.
11. Swagger habilitado.
12. Manejo global de errores.

No crear tablas automáticamente. Usar las tablas existentes del schema limago.
```

---

## 19. Observaciones finales

La implementación debe mantener coherencia entre:

```text
Modelo físico PostgreSQL/PostGIS
    ↓
Entidades JPA
    ↓
Repositorios
    ↓
Servicios de negocio
    ↓
Controllers REST
    ↓
Eventos operativos
    ↓
Consulta rápida
    ↓
ML/Data Lake simulado
```

La prioridad es entregar una demo funcional y convincente para la hackatón, sin perder la estructura necesaria para continuar el proyecto después.
