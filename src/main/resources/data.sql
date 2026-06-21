-- ==============================================
-- Datos de prueba para la API de Pólizas
-- Se cargan automáticamente al iniciar la app
-- ==============================================

-- -----------------------------------------------
-- Póliza INDIVIDUAL #1 (ACTIVA)
-- Tomador = Asegurado = Arrendatario
-- Beneficiario = Arrendador
-- Canon: $1.500.000 × 12 meses = Prima $18.000.000
-- -----------------------------------------------
INSERT INTO polizas (id, tipo, estado, tomador, asegurado, beneficiario, canon_mensual, prima, fecha_inicio, fecha_fin, meses_vigencia)
VALUES (1, 'INDIVIDUAL', 'ACTIVA', 'Carlos Pérez', 'Carlos Pérez', 'María López', 1500000.00, 18000000.00, '2025-01-01', '2026-01-01', 12);

INSERT INTO riesgos (id, poliza_id, descripcion, arrendatario, arrendador, canon_mensual, estado)
VALUES (1, 1, 'Apartamento 301 - Edificio Central', 'Carlos Pérez', 'María López', 1500000.00, 'ACTIVO');

-- -----------------------------------------------
-- Póliza COLECTIVA #2 (ACTIVA)
-- Tomador = Inmobiliaria
-- Múltiples riesgos (arrendatarios/inmuebles)
-- Canon: $2.000.000 × 12 meses = Prima $24.000.000
-- -----------------------------------------------
INSERT INTO polizas (id, tipo, estado, tomador, asegurado, beneficiario, canon_mensual, prima, fecha_inicio, fecha_fin, meses_vigencia)
VALUES (2, 'COLECTIVA', 'ACTIVA', 'Inmobiliaria ABC SAS', 'Arrendatarios Varios', 'Propietarios Asociados', 2000000.00, 24000000.00, '2025-01-01', '2026-01-01', 12);

INSERT INTO riesgos (id, poliza_id, descripcion, arrendatario, arrendador, canon_mensual, estado)
VALUES (2, 2, 'Casa 15 - Conjunto Residencial Norte', 'Juan García', 'Inversiones XYZ', 2000000.00, 'ACTIVO');

INSERT INTO riesgos (id, poliza_id, descripcion, arrendatario, arrendador, canon_mensual, estado)
VALUES (3, 2, 'Local 3 - Centro Comercial Sur', 'Ana Rodríguez', 'Propiedades ABC', 3500000.00, 'ACTIVO');

INSERT INTO riesgos (id, poliza_id, descripcion, arrendatario, arrendador, canon_mensual, estado)
VALUES (4, 2, 'Apartamento 1201 - Torre Empresarial', 'Pedro Martínez', 'Grupo Inmobiliario SAS', 2800000.00, 'ACTIVO');

-- -----------------------------------------------
-- Póliza INDIVIDUAL #3 (CANCELADA - para probar validaciones)
-- -----------------------------------------------
INSERT INTO polizas (id, tipo, estado, tomador, asegurado, beneficiario, canon_mensual, prima, fecha_inicio, fecha_fin, meses_vigencia)
VALUES (3, 'INDIVIDUAL', 'CANCELADA', 'Luis Ramírez', 'Luis Ramírez', 'Sandra Torres', 1200000.00, 14400000.00, '2024-06-01', '2025-06-01', 12);

INSERT INTO riesgos (id, poliza_id, descripcion, arrendatario, arrendador, canon_mensual, estado)
VALUES (5, 3, 'Apartamento 502 - Edificio Parque', 'Luis Ramírez', 'Sandra Torres', 1200000.00, 'CANCELADO');

-- -----------------------------------------------
-- Reiniciar secuencias para evitar conflictos
-- de ID al insertar nuevos registros
-- -----------------------------------------------
ALTER TABLE polizas ALTER COLUMN id RESTART WITH 100;
ALTER TABLE riesgos ALTER COLUMN id RESTART WITH 100;
