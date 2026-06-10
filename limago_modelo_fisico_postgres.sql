
-- ============================================================
-- LIMA GO! - MODELO FISICO POSTGRESQL + POSTGIS
-- Ejecutar en pgAdmin sobre la base de datos creada.
-- Requisitos: extension PostGIS disponible en el servidor.
-- ============================================================

CREATE EXTENSION IF NOT EXISTS postgis;
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE SCHEMA IF NOT EXISTS limago;
SET search_path TO limago, public;

-- ============================================================
-- FUNCION UPDATED_AT
-- ============================================================

CREATE OR REPLACE FUNCTION limago.fn_set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- ============================================================
-- 1. SEGURIDAD Y USUARIOS
-- ============================================================

CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    document_type VARCHAR(20),
    document_number VARCHAR(30),
    first_name VARCHAR(120) NOT NULL,
    last_name VARCHAR(120),
    email VARCHAR(160) UNIQUE,
    phone VARCHAR(30),
    password_hash TEXT NOT NULL,
    user_type VARCHAR(30) NOT NULL DEFAULT 'CITIZEN',
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    last_login_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_users_document UNIQUE (document_type, document_number),
    CONSTRAINT ck_users_type CHECK (user_type IN ('CITIZEN','DRIVER','OPERATOR','INSPECTOR','ADMIN','AUTHORITY')),
    CONSTRAINT ck_users_status CHECK (status IN ('ACTIVE','INACTIVE','BLOCKED','SUSPENDED'))
);

CREATE TABLE IF NOT EXISTS roles (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(80) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    description TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS user_roles (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_user_roles UNIQUE (user_id, role_id)
);

CREATE TABLE IF NOT EXISTS permissions (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    description TEXT,
    module VARCHAR(80) NOT NULL
);

CREATE TABLE IF NOT EXISTS role_permissions (
    id BIGSERIAL PRIMARY KEY,
    role_id BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    permission_id BIGINT NOT NULL REFERENCES permissions(id) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_role_permissions UNIQUE (role_id, permission_id)
);

CREATE TABLE IF NOT EXISTS auth_sessions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    jwt_id VARCHAR(120),
    device_id VARCHAR(120),
    ip_address VARCHAR(80),
    user_agent TEXT,
    issued_at TIMESTAMP NOT NULL DEFAULT NOW(),
    expires_at TIMESTAMP NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE
);

-- ============================================================
-- 2. CANALES Y SESIONES
-- ============================================================

CREATE TABLE IF NOT EXISTS access_channels (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    description TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT ck_channel_code CHECK (code IN ('APP','WEB','USSD','SMS','GPS_DEVICE','PAYMENT_GATEWAY','API_EXTERNAL'))
);

CREATE TABLE IF NOT EXISTS client_devices (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    device_type VARCHAR(30) NOT NULL,
    device_identifier VARCHAR(160) NOT NULL UNIQUE,
    os VARCHAR(80),
    app_version VARCHAR(40),
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS ussd_sessions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    phone VARCHAR(30) NOT NULL,
    session_code VARCHAR(120) NOT NULL,
    current_step VARCHAR(80),
    input_text TEXT,
    response_text TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT ck_ussd_status CHECK (status IN ('OPEN','CLOSED','EXPIRED'))
);

-- ============================================================
-- 3. CATALOGO GEOESPACIAL Y OPERACIONAL
-- ============================================================

CREATE TABLE IF NOT EXISTS districts (
    id BIGSERIAL PRIMARY KEY,
    ubigeo VARCHAR(20) UNIQUE,
    name VARCHAR(120) NOT NULL,
    province VARCHAR(120) DEFAULT 'Lima',
    region VARCHAR(120) DEFAULT 'Lima',
    boundary_geom geometry(MultiPolygon, 4326),
    boundary_geojson JSONB,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE'
);

CREATE TABLE IF NOT EXISTS zones (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(60) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    zone_type VARCHAR(50) NOT NULL DEFAULT 'OPERATIONAL_ZONE',
    district_id BIGINT REFERENCES districts(id) ON DELETE SET NULL,
    boundary_geom geometry(MultiPolygon, 4326),
    center_geom geometry(Point, 4326),
    boundary_geojson JSONB,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE'
);

CREATE TABLE IF NOT EXISTS transport_operators (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(160) NOT NULL,
    ruc VARCHAR(20),
    contact_name VARCHAR(160),
    contact_phone VARCHAR(30),
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS routes (
    id BIGSERIAL PRIMARY KEY,
    operator_id BIGINT REFERENCES transport_operators(id) ON DELETE SET NULL,
    code VARCHAR(80) NOT NULL UNIQUE,
    name VARCHAR(160) NOT NULL,
    origin_name VARCHAR(160),
    destination_name VARCHAR(160),
    origin_latitude NUMERIC(10,7),
    origin_longitude NUMERIC(10,7),
    destination_latitude NUMERIC(10,7),
    destination_longitude NUMERIC(10,7),
    origin_geom geometry(Point, 4326),
    destination_geom geometry(Point, 4326),
    route_geom geometry(LineString, 4326),
    route_geojson JSONB,
    route_type VARCHAR(40) NOT NULL DEFAULT 'BUS',
    estimated_distance_km NUMERIC(10,2),
    base_eta_minutes INTEGER,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS stops (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(80) NOT NULL UNIQUE,
    name VARCHAR(160) NOT NULL,
    description TEXT,
    latitude NUMERIC(10,7) NOT NULL,
    longitude NUMERIC(10,7) NOT NULL,
    geom geometry(Point, 4326) NOT NULL,
    address VARCHAR(240),
    district_id BIGINT REFERENCES districts(id) ON DELETE SET NULL,
    zone_id BIGINT REFERENCES zones(id) ON DELETE SET NULL,
    stop_type VARCHAR(40) NOT NULL DEFAULT 'BUS_STOP',
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS route_stops (
    id BIGSERIAL PRIMARY KEY,
    route_id BIGINT NOT NULL REFERENCES routes(id) ON DELETE CASCADE,
    stop_id BIGINT NOT NULL REFERENCES stops(id) ON DELETE CASCADE,
    stop_order INTEGER NOT NULL,
    direction VARCHAR(20) NOT NULL DEFAULT 'OUTBOUND',
    distance_from_origin_km NUMERIC(10,2),
    average_time_from_origin_min INTEGER,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT uk_route_stops_order UNIQUE (route_id, direction, stop_order),
    CONSTRAINT uk_route_stops_stop UNIQUE (route_id, stop_id, direction),
    CONSTRAINT ck_route_stops_direction CHECK (direction IN ('OUTBOUND','INBOUND'))
);

CREATE TABLE IF NOT EXISTS vehicles (
    id BIGSERIAL PRIMARY KEY,
    operator_id BIGINT REFERENCES transport_operators(id) ON DELETE SET NULL,
    route_id BIGINT REFERENCES routes(id) ON DELETE SET NULL,
    plate_number VARCHAR(20) NOT NULL UNIQUE,
    vehicle_code VARCHAR(80) UNIQUE,
    capacity INTEGER,
    vehicle_type VARCHAR(40) NOT NULL DEFAULT 'BUS',
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS drivers (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    license_number VARCHAR(60),
    license_category VARCHAR(30),
    operator_id BIGINT REFERENCES transport_operators(id) ON DELETE SET NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS vehicle_assignments (
    id BIGSERIAL PRIMARY KEY,
    vehicle_id BIGINT NOT NULL REFERENCES vehicles(id) ON DELETE CASCADE,
    driver_id BIGINT REFERENCES drivers(id) ON DELETE SET NULL,
    route_id BIGINT NOT NULL REFERENCES routes(id) ON DELETE CASCADE,
    assignment_date DATE NOT NULL,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP,
    status VARCHAR(30) NOT NULL DEFAULT 'PLANNED'
);

-- ============================================================
-- 4. VIAJES, CONSULTAS Y RECOMENDACIONES
-- ============================================================

CREATE TABLE IF NOT EXISTS trips (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    vehicle_id BIGINT NOT NULL REFERENCES vehicles(id) ON DELETE CASCADE,
    driver_id BIGINT REFERENCES drivers(id) ON DELETE SET NULL,
    route_id BIGINT NOT NULL REFERENCES routes(id) ON DELETE CASCADE,
    start_stop_id BIGINT REFERENCES stops(id) ON DELETE SET NULL,
    end_stop_id BIGINT REFERENCES stops(id) ON DELETE SET NULL,
    started_at TIMESTAMP,
    ended_at TIMESTAMP,
    status VARCHAR(30) NOT NULL DEFAULT 'PLANNED',
    actual_duration_min INTEGER,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS route_searches (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    channel_id BIGINT REFERENCES access_channels(id) ON DELETE SET NULL,
    origin_text VARCHAR(240),
    destination_text VARCHAR(240),
    origin_latitude NUMERIC(10,7),
    origin_longitude NUMERIC(10,7),
    destination_latitude NUMERIC(10,7),
    destination_longitude NUMERIC(10,7),
    origin_geom geometry(Point, 4326),
    destination_geom geometry(Point, 4326),
    requested_at TIMESTAMP NOT NULL DEFAULT NOW(),
    status VARCHAR(30) NOT NULL DEFAULT 'SUCCESS',
    event_id UUID
);

CREATE TABLE IF NOT EXISTS route_recommendations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    route_search_id UUID NOT NULL REFERENCES route_searches(id) ON DELETE CASCADE,
    recommended_route_id BIGINT REFERENCES routes(id) ON DELETE SET NULL,
    eta_minutes INTEGER,
    estimated_cost NUMERIC(10,2),
    transfers_count INTEGER DEFAULT 0,
    congestion_level VARCHAR(30),
    occupancy_level VARCHAR(30),
    recommendation_text TEXT,
    model_version VARCHAR(80),
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS favorite_routes (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    route_id BIGINT NOT NULL REFERENCES routes(id) ON DELETE CASCADE,
    alias VARCHAR(120),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_favorite_routes UNIQUE (user_id, route_id)
);

CREATE TABLE IF NOT EXISTS payments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    trip_id UUID REFERENCES trips(id) ON DELETE SET NULL,
    channel_id BIGINT REFERENCES access_channels(id) ON DELETE SET NULL,
    payment_reference VARCHAR(160),
    amount NUMERIC(10,2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'PEN',
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    paid_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ============================================================
-- 5. REPORTES, INCIDENTES Y ALERTAS
-- ============================================================

CREATE TABLE IF NOT EXISTS citizen_reports (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    channel_id BIGINT REFERENCES access_channels(id) ON DELETE SET NULL,
    report_type VARCHAR(40) NOT NULL DEFAULT 'OTHER',
    description TEXT,
    latitude NUMERIC(10,7),
    longitude NUMERIC(10,7),
    geom geometry(Point, 4326),
    district_id BIGINT REFERENCES districts(id) ON DELETE SET NULL,
    zone_id BIGINT REFERENCES zones(id) ON DELETE SET NULL,
    route_id BIGINT REFERENCES routes(id) ON DELETE SET NULL,
    stop_id BIGINT REFERENCES stops(id) ON DELETE SET NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'RECEIVED',
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    validated_by UUID REFERENCES users(id) ON DELETE SET NULL,
    validated_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS incidents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    incident_type VARCHAR(50) NOT NULL DEFAULT 'OTHER',
    title VARCHAR(180) NOT NULL,
    description TEXT,
    severity VARCHAR(30) NOT NULL DEFAULT 'MEDIUM',
    district_id BIGINT REFERENCES districts(id) ON DELETE SET NULL,
    zone_id BIGINT REFERENCES zones(id) ON DELETE SET NULL,
    route_id BIGINT REFERENCES routes(id) ON DELETE SET NULL,
    stop_id BIGINT REFERENCES stops(id) ON DELETE SET NULL,
    latitude NUMERIC(10,7),
    longitude NUMERIC(10,7),
    geom geometry(Point, 4326),
    affected_area_geom geometry(Polygon, 4326),
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    started_at TIMESTAMP NOT NULL DEFAULT NOW(),
    ended_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS alerts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    alert_type VARCHAR(50) NOT NULL DEFAULT 'SYSTEM',
    title VARCHAR(180) NOT NULL,
    message TEXT NOT NULL,
    severity VARCHAR(30) NOT NULL DEFAULT 'INFO',
    route_id BIGINT REFERENCES routes(id) ON DELETE SET NULL,
    stop_id BIGINT REFERENCES stops(id) ON DELETE SET NULL,
    zone_id BIGINT REFERENCES zones(id) ON DELETE SET NULL,
    incident_id UUID REFERENCES incidents(id) ON DELETE SET NULL,
    source VARCHAR(30) NOT NULL DEFAULT 'SYSTEM',
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    valid_from TIMESTAMP NOT NULL DEFAULT NOW(),
    valid_until TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS alert_recipients (
    id BIGSERIAL PRIMARY KEY,
    alert_id UUID NOT NULL REFERENCES alerts(id) ON DELETE CASCADE,
    user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    channel_id BIGINT REFERENCES access_channels(id) ON DELETE SET NULL,
    delivery_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    sent_at TIMESTAMP,
    read_at TIMESTAMP
);

-- ============================================================
-- 6. EVENTOS
-- ============================================================

CREATE TABLE IF NOT EXISTS event_types (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(120) NOT NULL UNIQUE,
    name VARCHAR(160) NOT NULL,
    description TEXT,
    category VARCHAR(80),
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE'
);

CREATE TABLE IF NOT EXISTS operational_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_type_id BIGINT NOT NULL REFERENCES event_types(id) ON DELETE RESTRICT,
    source VARCHAR(120),
    channel_id BIGINT REFERENCES access_channels(id) ON DELETE SET NULL,
    correlation_id UUID,
    user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    vehicle_id BIGINT REFERENCES vehicles(id) ON DELETE SET NULL,
    route_id BIGINT REFERENCES routes(id) ON DELETE SET NULL,
    stop_id BIGINT REFERENCES stops(id) ON DELETE SET NULL,
    district_id BIGINT REFERENCES districts(id) ON DELETE SET NULL,
    zone_id BIGINT REFERENCES zones(id) ON DELETE SET NULL,
    latitude NUMERIC(10,7),
    longitude NUMERIC(10,7),
    geom geometry(Point, 4326),
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    event_time TIMESTAMP NOT NULL,
    received_at TIMESTAMP NOT NULL DEFAULT NOW(),
    status VARCHAR(30) NOT NULL DEFAULT 'RECEIVED'
);

CREATE TABLE IF NOT EXISTS event_publications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_id UUID NOT NULL REFERENCES operational_events(id) ON DELETE CASCADE,
    topic_name VARCHAR(160) NOT NULL,
    message_key VARCHAR(160),
    published_at TIMESTAMP NOT NULL DEFAULT NOW(),
    status VARCHAR(30) NOT NULL DEFAULT 'PUBLISHED',
    error_message TEXT
);

CREATE TABLE IF NOT EXISTS event_processing_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_id UUID NOT NULL REFERENCES operational_events(id) ON DELETE CASCADE,
    consumer_name VARCHAR(120) NOT NULL,
    processing_status VARCHAR(30) NOT NULL,
    started_at TIMESTAMP NOT NULL DEFAULT NOW(),
    finished_at TIMESTAMP,
    error_message TEXT
);

ALTER TABLE route_searches
    DROP CONSTRAINT IF EXISTS fk_route_searches_event;

ALTER TABLE route_searches
    ADD CONSTRAINT fk_route_searches_event
    FOREIGN KEY (event_id) REFERENCES operational_events(id) ON DELETE SET NULL;

-- ============================================================
-- 7. ESTADO OPERACIONAL EN TIEMPO REAL
-- ============================================================

CREATE TABLE IF NOT EXISTS vehicle_locations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    vehicle_id BIGINT NOT NULL REFERENCES vehicles(id) ON DELETE CASCADE,
    route_id BIGINT REFERENCES routes(id) ON DELETE SET NULL,
    latitude NUMERIC(10,7) NOT NULL,
    longitude NUMERIC(10,7) NOT NULL,
    geom geometry(Point, 4326) NOT NULL,
    speed_kmh NUMERIC(10,2),
    heading NUMERIC(10,2),
    occupancy_level VARCHAR(30),
    recorded_at TIMESTAMP NOT NULL,
    received_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS route_status (
    id BIGSERIAL PRIMARY KEY,
    route_id BIGINT NOT NULL UNIQUE REFERENCES routes(id) ON DELETE CASCADE,
    status VARCHAR(30) NOT NULL DEFAULT 'NORMAL',
    congestion_level VARCHAR(30) NOT NULL DEFAULT 'LOW',
    occupancy_level VARCHAR(30) NOT NULL DEFAULT 'LOW',
    current_eta_minutes INTEGER,
    active_vehicles_count INTEGER NOT NULL DEFAULT 0,
    last_event_id UUID REFERENCES operational_events(id) ON DELETE SET NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS stop_status (
    id BIGSERIAL PRIMARY KEY,
    stop_id BIGINT NOT NULL UNIQUE REFERENCES stops(id) ON DELETE CASCADE,
    status VARCHAR(30) NOT NULL DEFAULT 'NORMAL',
    demand_level VARCHAR(30) NOT NULL DEFAULT 'LOW',
    estimated_wait_min INTEGER,
    last_event_id UUID REFERENCES operational_events(id) ON DELETE SET NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS eta_predictions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    route_id BIGINT REFERENCES routes(id) ON DELETE SET NULL,
    stop_id BIGINT REFERENCES stops(id) ON DELETE SET NULL,
    vehicle_id BIGINT REFERENCES vehicles(id) ON DELETE SET NULL,
    origin_latitude NUMERIC(10,7),
    origin_longitude NUMERIC(10,7),
    destination_latitude NUMERIC(10,7),
    destination_longitude NUMERIC(10,7),
    origin_geom geometry(Point, 4326),
    destination_geom geometry(Point, 4326),
    eta_minutes INTEGER NOT NULL,
    confidence NUMERIC(5,4),
    model_version VARCHAR(80),
    features_snapshot JSONB NOT NULL DEFAULT '{}'::jsonb,
    predicted_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ============================================================
-- 8. FEATURE STORE ONLINE
-- ============================================================

CREATE TABLE IF NOT EXISTS feature_definitions (
    id BIGSERIAL PRIMARY KEY,
    feature_key VARCHAR(160) NOT NULL UNIQUE,
    name VARCHAR(160) NOT NULL,
    description TEXT,
    entity_type VARCHAR(40) NOT NULL,
    data_type VARCHAR(40) NOT NULL,
    online_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    offline_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS online_features (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    entity_type VARCHAR(40) NOT NULL,
    entity_id VARCHAR(80) NOT NULL,
    feature_key VARCHAR(160) NOT NULL,
    feature_value JSONB NOT NULL,
    value_type VARCHAR(40) NOT NULL DEFAULT 'JSON',
    event_time TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    ttl_seconds INTEGER,
    CONSTRAINT uk_online_features UNIQUE (entity_type, entity_id, feature_key)
);

-- ============================================================
-- 9. DATA LAKE SIMULADO E HISTORICO
-- ============================================================

CREATE TABLE IF NOT EXISTS datalake_files (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    zone VARCHAR(30) NOT NULL,
    dataset_name VARCHAR(160) NOT NULL,
    file_path TEXT NOT NULL,
    file_format VARCHAR(30) NOT NULL,
    records_count INTEGER DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    status VARCHAR(30) NOT NULL DEFAULT 'CREATED'
);

CREATE TABLE IF NOT EXISTS etl_jobs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    job_name VARCHAR(160) NOT NULL,
    source_zone VARCHAR(30),
    target_zone VARCHAR(30),
    status VARCHAR(30) NOT NULL DEFAULT 'RUNNING',
    started_at TIMESTAMP NOT NULL DEFAULT NOW(),
    finished_at TIMESTAMP,
    records_in INTEGER DEFAULT 0,
    records_out INTEGER DEFAULT 0,
    error_message TEXT
);

CREATE TABLE IF NOT EXISTS offline_feature_datasets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    dataset_name VARCHAR(160) NOT NULL,
    version VARCHAR(40) NOT NULL,
    file_path TEXT NOT NULL,
    feature_count INTEGER DEFAULT 0,
    records_count INTEGER DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'READY',
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_offline_dataset_version UNIQUE (dataset_name, version)
);

-- ============================================================
-- 10. MACHINE LEARNING Y VERSIONAMIENTO
-- ============================================================

CREATE TABLE IF NOT EXISTS ml_models (
    id BIGSERIAL PRIMARY KEY,
    model_code VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(160) NOT NULL,
    description TEXT,
    model_type VARCHAR(50) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS model_versions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    model_id BIGINT NOT NULL REFERENCES ml_models(id) ON DELETE CASCADE,
    version VARCHAR(40) NOT NULL,
    algorithm VARCHAR(120),
    artifact_path TEXT,
    training_dataset_id UUID REFERENCES offline_feature_datasets(id) ON DELETE SET NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'TRAINED',
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    deployed_at TIMESTAMP,
    CONSTRAINT uk_model_version UNIQUE (model_id, version)
);

CREATE TABLE IF NOT EXISTS model_training_runs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    model_id BIGINT NOT NULL REFERENCES ml_models(id) ON DELETE CASCADE,
    model_version_id UUID REFERENCES model_versions(id) ON DELETE SET NULL,
    dataset_id UUID REFERENCES offline_feature_datasets(id) ON DELETE SET NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'RUNNING',
    parameters JSONB NOT NULL DEFAULT '{}'::jsonb,
    metrics JSONB NOT NULL DEFAULT '{}'::jsonb,
    started_at TIMESTAMP NOT NULL DEFAULT NOW(),
    finished_at TIMESTAMP,
    error_message TEXT
);

CREATE TABLE IF NOT EXISTS model_deployments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    model_version_id UUID NOT NULL REFERENCES model_versions(id) ON DELETE CASCADE,
    environment VARCHAR(30) NOT NULL DEFAULT 'DEV',
    endpoint_url TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    deployed_by UUID REFERENCES users(id) ON DELETE SET NULL,
    deployed_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS ml_inference_requests (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    model_version_id UUID REFERENCES model_versions(id) ON DELETE SET NULL,
    request_payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    response_payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    latency_ms INTEGER,
    status VARCHAR(30) NOT NULL DEFAULT 'SUCCESS',
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ============================================================
-- 11. ADMINISTRACION, AUDITORIA Y OBSERVABILIDAD
-- ============================================================

CREATE TABLE IF NOT EXISTS system_parameters (
    id BIGSERIAL PRIMARY KEY,
    param_key VARCHAR(120) NOT NULL UNIQUE,
    param_value TEXT,
    description TEXT,
    module VARCHAR(80),
    updated_by UUID REFERENCES users(id) ON DELETE SET NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS business_rules (
    id BIGSERIAL PRIMARY KEY,
    rule_code VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(160) NOT NULL,
    description TEXT,
    condition_expression TEXT,
    action_expression TEXT,
    priority INTEGER NOT NULL DEFAULT 100,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    action VARCHAR(160) NOT NULL,
    entity_name VARCHAR(120),
    entity_id VARCHAR(120),
    old_value JSONB,
    new_value JSONB,
    ip_address VARCHAR(80),
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS api_request_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    channel_id BIGINT REFERENCES access_channels(id) ON DELETE SET NULL,
    method VARCHAR(20) NOT NULL,
    path TEXT NOT NULL,
    status_code INTEGER,
    latency_ms INTEGER,
    ip_address VARCHAR(80),
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS service_health_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    service_name VARCHAR(120) NOT NULL,
    status VARCHAR(30) NOT NULL,
    latency_ms INTEGER,
    message TEXT,
    checked_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ============================================================
-- 12. INDICES
-- ============================================================

-- Seguridad
CREATE INDEX IF NOT EXISTS idx_users_user_type ON users(user_type);
CREATE INDEX IF NOT EXISTS idx_users_status ON users(status);
CREATE INDEX IF NOT EXISTS idx_user_roles_user ON user_roles(user_id);
CREATE INDEX IF NOT EXISTS idx_auth_sessions_user ON auth_sessions(user_id);

-- Geoespacial
CREATE INDEX IF NOT EXISTS idx_districts_boundary_geom ON districts USING GIST(boundary_geom);
CREATE INDEX IF NOT EXISTS idx_zones_boundary_geom ON zones USING GIST(boundary_geom);
CREATE INDEX IF NOT EXISTS idx_zones_center_geom ON zones USING GIST(center_geom);
CREATE INDEX IF NOT EXISTS idx_routes_origin_geom ON routes USING GIST(origin_geom);
CREATE INDEX IF NOT EXISTS idx_routes_destination_geom ON routes USING GIST(destination_geom);
CREATE INDEX IF NOT EXISTS idx_routes_route_geom ON routes USING GIST(route_geom);
CREATE INDEX IF NOT EXISTS idx_stops_geom ON stops USING GIST(geom);
CREATE INDEX IF NOT EXISTS idx_vehicle_locations_geom ON vehicle_locations USING GIST(geom);
CREATE INDEX IF NOT EXISTS idx_reports_geom ON citizen_reports USING GIST(geom);
CREATE INDEX IF NOT EXISTS idx_incidents_geom ON incidents USING GIST(geom);
CREATE INDEX IF NOT EXISTS idx_incidents_area_geom ON incidents USING GIST(affected_area_geom);
CREATE INDEX IF NOT EXISTS idx_events_geom ON operational_events USING GIST(geom);

-- Catalogo / rutas / vehiculos
CREATE INDEX IF NOT EXISTS idx_routes_operator ON routes(operator_id);
CREATE INDEX IF NOT EXISTS idx_routes_status ON routes(status);
CREATE INDEX IF NOT EXISTS idx_stops_district ON stops(district_id);
CREATE INDEX IF NOT EXISTS idx_stops_zone ON stops(zone_id);
CREATE INDEX IF NOT EXISTS idx_route_stops_route ON route_stops(route_id);
CREATE INDEX IF NOT EXISTS idx_route_stops_stop ON route_stops(stop_id);
CREATE INDEX IF NOT EXISTS idx_vehicles_route ON vehicles(route_id);
CREATE INDEX IF NOT EXISTS idx_vehicles_operator ON vehicles(operator_id);

-- Consultas / recomendaciones
CREATE INDEX IF NOT EXISTS idx_trips_vehicle ON trips(vehicle_id);
CREATE INDEX IF NOT EXISTS idx_trips_route ON trips(route_id);
CREATE INDEX IF NOT EXISTS idx_route_searches_user ON route_searches(user_id);
CREATE INDEX IF NOT EXISTS idx_route_searches_requested_at ON route_searches(requested_at);
CREATE INDEX IF NOT EXISTS idx_recommendations_search ON route_recommendations(route_search_id);

-- Reportes / alertas
CREATE INDEX IF NOT EXISTS idx_reports_status ON citizen_reports(status);
CREATE INDEX IF NOT EXISTS idx_reports_route ON citizen_reports(route_id);
CREATE INDEX IF NOT EXISTS idx_incidents_status ON incidents(status);
CREATE INDEX IF NOT EXISTS idx_alerts_status ON alerts(status);
CREATE INDEX IF NOT EXISTS idx_alerts_route ON alerts(route_id);
CREATE INDEX IF NOT EXISTS idx_alert_recipients_user ON alert_recipients(user_id);

-- Eventos
CREATE INDEX IF NOT EXISTS idx_events_type ON operational_events(event_type_id);
CREATE INDEX IF NOT EXISTS idx_events_time ON operational_events(event_time);
CREATE INDEX IF NOT EXISTS idx_events_received_at ON operational_events(received_at);
CREATE INDEX IF NOT EXISTS idx_events_correlation_id ON operational_events(correlation_id);
CREATE INDEX IF NOT EXISTS idx_events_route ON operational_events(route_id);
CREATE INDEX IF NOT EXISTS idx_events_vehicle ON operational_events(vehicle_id);
CREATE INDEX IF NOT EXISTS idx_events_payload_gin ON operational_events USING GIN(payload);
CREATE INDEX IF NOT EXISTS idx_event_publications_event ON event_publications(event_id);
CREATE INDEX IF NOT EXISTS idx_event_processing_event ON event_processing_logs(event_id);

-- Tiempo real
CREATE INDEX IF NOT EXISTS idx_vehicle_locations_vehicle_time ON vehicle_locations(vehicle_id, recorded_at DESC);
CREATE INDEX IF NOT EXISTS idx_vehicle_locations_route_time ON vehicle_locations(route_id, recorded_at DESC);
CREATE INDEX IF NOT EXISTS idx_route_status_status ON route_status(status);
CREATE INDEX IF NOT EXISTS idx_stop_status_status ON stop_status(status);
CREATE INDEX IF NOT EXISTS idx_eta_predictions_route_time ON eta_predictions(route_id, predicted_at DESC);
CREATE INDEX IF NOT EXISTS idx_eta_features_gin ON eta_predictions USING GIN(features_snapshot);

-- Feature store
CREATE INDEX IF NOT EXISTS idx_online_features_entity ON online_features(entity_type, entity_id);
CREATE INDEX IF NOT EXISTS idx_online_features_key ON online_features(feature_key);
CREATE INDEX IF NOT EXISTS idx_online_features_value_gin ON online_features USING GIN(feature_value);

-- Data lake / ML
CREATE INDEX IF NOT EXISTS idx_datalake_files_dataset ON datalake_files(dataset_name);
CREATE INDEX IF NOT EXISTS idx_datalake_files_zone ON datalake_files(zone);
CREATE INDEX IF NOT EXISTS idx_etl_jobs_status ON etl_jobs(status);
CREATE INDEX IF NOT EXISTS idx_model_versions_model ON model_versions(model_id);
CREATE INDEX IF NOT EXISTS idx_model_versions_status ON model_versions(status);
CREATE INDEX IF NOT EXISTS idx_training_runs_model ON model_training_runs(model_id);
CREATE INDEX IF NOT EXISTS idx_model_deployments_version ON model_deployments(model_version_id);
CREATE INDEX IF NOT EXISTS idx_ml_inference_version ON ml_inference_requests(model_version_id);

-- Auditoria / logs
CREATE INDEX IF NOT EXISTS idx_audit_logs_user ON audit_logs(user_id);
CREATE INDEX IF NOT EXISTS idx_audit_logs_entity ON audit_logs(entity_name, entity_id);
CREATE INDEX IF NOT EXISTS idx_api_logs_created ON api_request_logs(created_at);
CREATE INDEX IF NOT EXISTS idx_service_health_service ON service_health_logs(service_name, checked_at DESC);

-- ============================================================
-- 13. TRIGGERS UPDATED_AT
-- ============================================================

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_users_updated_at') THEN
        CREATE TRIGGER trg_users_updated_at BEFORE UPDATE ON users
        FOR EACH ROW EXECUTE FUNCTION limago.fn_set_updated_at();
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_ussd_sessions_updated_at') THEN
        CREATE TRIGGER trg_ussd_sessions_updated_at BEFORE UPDATE ON ussd_sessions
        FOR EACH ROW EXECUTE FUNCTION limago.fn_set_updated_at();
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_routes_updated_at') THEN
        CREATE TRIGGER trg_routes_updated_at BEFORE UPDATE ON routes
        FOR EACH ROW EXECUTE FUNCTION limago.fn_set_updated_at();
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_stops_updated_at') THEN
        CREATE TRIGGER trg_stops_updated_at BEFORE UPDATE ON stops
        FOR EACH ROW EXECUTE FUNCTION limago.fn_set_updated_at();
    END IF;
END $$;

-- ============================================================
-- 14. DATA INICIAL
-- ============================================================

INSERT INTO roles (code, name, description) VALUES
('ROLE_CITIZEN','Ciudadano','Usuario ciudadano'),
('ROLE_DRIVER','Conductor','Usuario conductor'),
('ROLE_OPERATOR','Operador','Usuario operador'),
('ROLE_INSPECTOR','Fiscalizador','Usuario fiscalizador'),
('ROLE_ADMIN','Administrador','Administrador del sistema'),
('ROLE_AUTHORITY','Autoridad','Entidad o autoridad de transporte')
ON CONFLICT (code) DO NOTHING;

INSERT INTO access_channels (code, name, description) VALUES
('APP','Aplicación móvil','Canal app móvil'),
('WEB','Web','Canal web'),
('USSD','USSD','Canal USSD inclusivo'),
('SMS','SMS','Canal SMS'),
('GPS_DEVICE','GPS Vehículos','Canal de ubicación GPS'),
('PAYMENT_GATEWAY','Pasarela de pagos','Canal de pagos'),
('API_EXTERNAL','API Externa','Canal de integración externa')
ON CONFLICT (code) DO NOTHING;

INSERT INTO event_types (code, name, description, category) VALUES
('vehicle_location_updated','Ubicación de vehículo actualizada','Evento GPS de vehículo','GPS'),
('route_search_requested','Consulta de ruta solicitada','Usuario consulta una ruta','QUERY'),
('eta_calculated','ETA calculado','Predicción ETA generada','ML'),
('alert_generated','Alerta generada','Alerta creada por sistema u operador','ALERT'),
('citizen_report_submitted','Reporte ciudadano enviado','Reporte desde ciudadano','REPORT'),
('payment_confirmed','Pago confirmado','Confirmación de pago','PAYMENT'),
('route_status_changed','Estado de ruta cambiado','Cambio operativo de ruta','OPERATION')
ON CONFLICT (code) DO NOTHING;

INSERT INTO ml_models (model_code, name, description, model_type) VALUES
('ETA_MODEL','Modelo ETA','Predice tiempo estimado de llegada','ETA'),
('DEMAND_MODEL','Modelo de demanda','Predice demanda por zona y horario','DEMAND'),
('ROUTE_RECOMMENDER','Recomendador de rutas','Recomienda rutas según criterios operativos','RECOMMENDATION'),
('ANOMALY_DETECTOR','Detector de anomalías','Detecta eventos o patrones anómalos','ANOMALY')
ON CONFLICT (model_code) DO NOTHING;

-- ============================================================
-- 15. EJEMPLOS DE USO POSTGIS
-- ============================================================

-- Crear punto:
-- ST_SetSRID(ST_MakePoint(longitude, latitude), 4326)

-- Paraderos cercanos a un punto en 500 metros:
-- SELECT * FROM limago.stops
-- WHERE ST_DWithin(
--     geom::geography,
--     ST_SetSRID(ST_MakePoint(-77.0400, -12.0500), 4326)::geography,
--     500
-- );

-- Rutas que cruzan un distrito:
-- SELECT r.*
-- FROM limago.routes r
-- JOIN limago.districts d ON ST_Intersects(r.route_geom, d.boundary_geom)
-- WHERE d.name = 'Ate';
