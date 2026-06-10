-- ============================================================
-- SCRIPT DE DATOS FICTICIOS EXTENDIDO PARA LIMA GO! (LIMA, PERÚ)
-- Ejecutar en la base de datos limago_db
-- ============================================================

-- 1. Usuarios (Passwords fijos encriptados para MVP: 'password123')
INSERT INTO limago.users (id, email, password_hash, first_name, last_name, user_type, status)
VALUES 
    (gen_random_uuid(), 'admin@limago.pe', '$2a$10$rJ5I/Bw4qG9wV.Z9m.QJj.9aX4PZ/v.E2nQeNfO/3E8Xo1uC9v4G6', 'Admin', 'LimaGo', 'ADMIN', 'ACTIVE'),
    (gen_random_uuid(), 'operador@limago.pe', '$2a$10$rJ5I/Bw4qG9wV.Z9m.QJj.9aX4PZ/v.E2nQeNfO/3E8Xo1uC9v4G6', 'Juan', 'Perez', 'OPERATOR', 'ACTIVE'),
    (gen_random_uuid(), 'conductor1@limago.pe', '$2a$10$rJ5I/Bw4qG9wV.Z9m.QJj.9aX4PZ/v.E2nQeNfO/3E8Xo1uC9v4G6', 'Carlos', 'Gomez', 'DRIVER', 'ACTIVE'),
    (gen_random_uuid(), 'ciudadano1@limago.pe', '$2a$10$rJ5I/Bw4qG9wV.Z9m.QJj.9aX4PZ/v.E2nQeNfO/3E8Xo1uC9v4G6', 'Maria', 'Lopez', 'CITIZEN', 'ACTIVE')
ON CONFLICT DO NOTHING;

-- 2. Operadores de Transporte
INSERT INTO limago.transport_operators (id, name, ruc, status)
VALUES 
    (1, 'Consorcio Javier Prado Express', '20100000001', 'ACTIVE'),
    (2, 'Metropolitano de Lima', '20200000002', 'ACTIVE'),
    (3, 'Los Chinos S.A.', '20300000003', 'ACTIVE')
ON CONFLICT DO NOTHING;

-- 3. Distritos (Ate, San Isidro, Miraflores, Lima Cercado)
INSERT INTO limago.districts (id, ubigeo, name, province, region, status)
VALUES 
    (1, '150103', 'Ate', 'Lima', 'Lima', 'ACTIVE'),
    (2, '150131', 'San Isidro', 'Lima', 'Lima', 'ACTIVE'),
    (3, '150122', 'Miraflores', 'Lima', 'Lima', 'ACTIVE'),
    (4, '150101', 'Lima Cercado', 'Lima', 'Lima', 'ACTIVE')
ON CONFLICT DO NOTHING;

-- 4. Zonas
INSERT INTO limago.zones (id, district_id, code, name, zone_type, status, center_geom)
VALUES 
    (1, 1, 'Z-ATE-01', 'Zona Este Monumental', 'RESIDENTIAL', 'ACTIVE', ST_SetSRID(ST_MakePoint(-76.9189, -12.0255), 4326)),
    (2, 2, 'Z-SI-01', 'Centro Financiero', 'COMMERCIAL', 'ACTIVE', ST_SetSRID(ST_MakePoint(-77.0263, -12.0975), 4326)),
    (3, 3, 'Z-MIR-01', 'Ovalo Miraflores', 'COMMERCIAL', 'ACTIVE', ST_SetSRID(ST_MakePoint(-77.0305, -12.1216), 4326))
ON CONFLICT DO NOTHING;

-- 5. Paraderos (Stops)
INSERT INTO limago.stops (id, district_id, zone_id, code, name, latitude, longitude, geom, stop_type, status)
VALUES 
    (1, 1, 1, 'P-001', 'Paradero Ceres Medio', -12.0255, -76.9189, ST_SetSRID(ST_MakePoint(-76.9189, -12.0255), 4326), 'BUS_STOP', 'ACTIVE'),
    (2, 1, 1, 'P-002', 'Paradero Mayorazgo', -12.0496, -76.9427, ST_SetSRID(ST_MakePoint(-76.9427, -12.0496), 4326), 'BUS_STOP', 'ACTIVE'),
    (3, 2, 2, 'P-003', 'Paradero Masias', -12.0883, -77.0251, ST_SetSRID(ST_MakePoint(-77.0251, -12.0883), 4326), 'STATION', 'ACTIVE'),
    (4, 2, 2, 'P-004', 'Paradero Canaval y Moreyra', -12.0975, -77.0263, ST_SetSRID(ST_MakePoint(-77.0263, -12.0975), 4326), 'STATION', 'ACTIVE'),
    (5, 3, 3, 'P-005', 'Paradero Ricardo Palma', -12.1189, -77.0287, ST_SetSRID(ST_MakePoint(-77.0287, -12.1189), 4326), 'STATION', 'ACTIVE')
ON CONFLICT DO NOTHING;

-- 6. Rutas
INSERT INTO limago.routes (id, operator_id, code, name, origin_name, destination_name, origin_latitude, origin_longitude, destination_latitude, destination_longitude, origin_geom, destination_geom, route_type, base_eta_minutes, status)
VALUES 
    (1, 1, 'COR-201', 'Corredor Rojo 201 (Ceres - San Miguel)', 'Ceres (Ate)', 'Faucett (San Miguel)', -12.0255, -76.9189, -12.0744, -77.0911, ST_SetSRID(ST_MakePoint(-76.9189, -12.0255), 4326), ST_SetSRID(ST_MakePoint(-77.0911, -12.0744), 4326), 'CORREDOR', 90, 'ACTIVE'),
    (2, 2, 'MET-EXP-1', 'Metropolitano Expreso 1', 'Terminal Matellini', 'Estación Central', -12.1691, -77.0187, -12.0577, -77.0366, ST_SetSRID(ST_MakePoint(-77.0187, -12.1691), 4326), ST_SetSRID(ST_MakePoint(-77.0366, -12.0577), 4326), 'BRT', 45, 'ACTIVE')
ON CONFLICT DO NOTHING;

-- 7. Asociar Paraderos a Rutas (Route_Stops)
INSERT INTO limago.route_stops (route_id, stop_id, stop_order, status)
VALUES 
    (1, 1, 1, 'ACTIVE'),
    (1, 2, 2, 'ACTIVE'),
    (1, 3, 3, 'ACTIVE'),
    (2, 4, 1, 'ACTIVE'),
    (2, 5, 2, 'ACTIVE')
ON CONFLICT DO NOTHING;

-- 8. Vehículos
INSERT INTO limago.vehicles (id, operator_id, route_id, plate_number, vehicle_code, vehicle_type, capacity, status)
VALUES 
    (1, 1, 1, 'ABC-123', 'BUS-001', 'ARTICULATED_BUS', 120, 'ACTIVE'),
    (2, 1, 1, 'XYZ-987', 'BUS-002', 'BUS', 80, 'ACTIVE'),
    (3, 2, 2, 'QWE-456', 'MET-001', 'ARTICULATED_BUS', 160, 'ACTIVE')
ON CONFLICT DO NOTHING;

-- 9. Ubicaciones GPS
INSERT INTO limago.vehicle_locations (id, vehicle_id, route_id, latitude, longitude, geom, speed_kmh, recorded_at)
VALUES 
    (gen_random_uuid(), 1, 1, -12.0300, -76.9200, ST_SetSRID(ST_MakePoint(-76.9200, -12.0300), 4326), 25.5, NOW()),
    (gen_random_uuid(), 3, 2, -12.1000, -77.0270, ST_SetSRID(ST_MakePoint(-77.0270, -12.1000), 4326), 40.0, NOW())
ON CONFLICT DO NOTHING;

-- ============================================================
-- NUEVOS DATOS PARA MÓDULOS DEL SPRINT 6, 7 y 8
-- ============================================================

-- 10. Reportes Ciudadanos e Incidentes Operacionales (Sprint 6)
INSERT INTO limago.citizen_reports (id, route_id, report_type, description, latitude, longitude, geom, status)
VALUES 
    (gen_random_uuid(), 1, 'TRAFFIC', 'Tráfico denso cerca a Mayorazgo', -12.0496, -76.9427, ST_SetSRID(ST_MakePoint(-76.9427, -12.0496), 4326), 'RECEIVED'),
    (gen_random_uuid(), 2, 'SECURITY', 'Incidente de seguridad en Metropolitano', -12.0975, -77.0263, ST_SetSRID(ST_MakePoint(-77.0263, -12.0975), 4326), 'RECEIVED');

INSERT INTO limago.incidents (id, route_id, incident_type, title, severity, description, latitude, longitude, geom, status)
VALUES 
    (gen_random_uuid(), 1, 'ACCIDENT', 'Choque en vía', 'HIGH', 'Choque en la vía bloquea carril', -12.0496, -76.9427, ST_SetSRID(ST_MakePoint(-76.9427, -12.0496), 4326), 'OPEN');

INSERT INTO limago.alerts (id, route_id, alert_type, severity, title, message, valid_from, valid_until, status)
VALUES 
    (gen_random_uuid(), 1, 'TRAFFIC_CONGESTION', 'HIGH', 'Alta Congestión en Corredor', 'Velocidad inusualmente baja reportada por vehículos.', NOW(), NOW() + interval '2 hours', 'ACTIVE');

-- 11. Model Registry e Inteligencia Artificial (Sprint 7)
-- (Los modelos principales se insertaron en el script SQL físico, insertaremos Versiones)
INSERT INTO limago.model_versions (id, model_id, version, hyperparameters, metrics, artifact_path, status, created_at)
VALUES 
    (gen_random_uuid(), (SELECT id FROM limago.ml_models WHERE model_code = 'ETA_MODEL'), 'v1.0.0', '{"learning_rate": 0.01}', '{"rmse": 2.5, "accuracy": 0.89}', 's3://limago-models/eta_v1.pkl', 'TRAINED', NOW()),
    (gen_random_uuid(), (SELECT id FROM limago.ml_models WHERE model_code = 'DEMAND_MODEL'), 'v2.1.0', '{"estimators": 100}', '{"mae": 10.2}', 's3://limago-models/demand_v2.pkl', 'DEPLOYED', NOW());

-- 12. Data Lake y ETL Jobs (Sprint 7)
INSERT INTO limago.datalake_files (id, zone, dataset_name, file_path, file_format, records_count, status, created_at)
VALUES 
    (gen_random_uuid(), 'RAW', 'gps_dump_2026_06', 's3://limago-lake/raw/gps/202606.json', 'JSONL', 150000, 'AVAILABLE', NOW()),
    (gen_random_uuid(), 'CURATED', 'clean_stops_2026', 's3://limago-lake/curated/stops/2026.parquet', 'PARQUET', 500, 'AVAILABLE', NOW());

INSERT INTO limago.etl_jobs (id, job_name, source_zone, target_zone, status, started_at, finished_at, records_in, records_out, error_message)
VALUES 
    (gen_random_uuid(), 'Clean GPS Data', 'RAW', 'CURATED', 'SUCCESS', NOW() - interval '1 hour', NOW(), 150000, 149500, NULL),
    (gen_random_uuid(), 'Calculate Night Demand', 'CURATED', 'OFFLINE_FEATURE_STORE', 'RUNNING', NOW(), NULL, 0, 0, NULL);

-- 13. Parámetros y Reglas de Negocio (Sprint 8)
INSERT INTO limago.system_parameters (param_key, param_value, description, module, created_at, updated_at)
VALUES 
    ('ENABLE_ETA_ML', 'true', 'Activa el ETA avanzado con Machine Learning', 'OPERATIONS', NOW(), NOW()),
    ('MAX_SPEED_LIMIT_KMH', '80', 'Velocidad máxima permitida en vías urbanas', 'OPERATIONS', NOW(), NOW()),
    ('CITIZEN_REPORTS_ENABLED', 'true', 'Habilita la recepción de reportes ciudadanos', 'REPORTS', NOW(), NOW());

INSERT INTO limago.business_rules (rule_code, name, condition_expression, action_expression, priority, status)
VALUES 
    ('RUL-CONGESTION-01', 'Regla de congestión alta', 'speed < 15 and active_vehicles > 2', 'status = HIGH_CONGESTION', 100, 'ACTIVE');

-- 14. Logs de Observabilidad (Sprint 8)
INSERT INTO limago.api_request_logs (id, method, path, status_code, latency_ms, ip_address, created_at)
VALUES 
    (gen_random_uuid(), 'GET', '/api/operations/eta', 200, 45, '192.168.1.10', NOW() - interval '5 minutes'),
    (gen_random_uuid(), 'POST', '/api/reports', 201, 120, '10.0.0.5', NOW() - interval '10 minutes');

INSERT INTO limago.service_health_logs (id, service_name, status, latency_ms, message, checked_at)
VALUES 
    (gen_random_uuid(), 'catalog-service', 'UP', 12, 'Service is operating normally', NOW()),
    (gen_random_uuid(), 'ml-service', 'UP', 85, 'Model inference healthy', NOW());
