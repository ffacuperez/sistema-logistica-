-- ============================================
-- SCRIPT DE INICIALIZACIÓN - MS_LOGISTICA
-- ============================================

-- Crear tablas si no existen
CREATE TABLE IF NOT EXISTS tarifa (
    id_tarifa SERIAL PRIMARY KEY,
    descripcion VARCHAR(255),
    valor DOUBLE PRECISION,
    tipo VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS deposito (
    id_deposito SERIAL PRIMARY KEY,
    nombre VARCHAR(255),
    direccion VARCHAR(255),
    direccion_latitud VARCHAR(50),
    direccion_longitud VARCHAR(50),
    costo_estadia_diario DOUBLE PRECISION
);

CREATE TABLE IF NOT EXISTS solicitud (
    id_solicitud SERIAL PRIMARY KEY,
    id_cliente INTEGER,
    id_contenedor INTEGER,
    estado VARCHAR(20),
    costo_estimado DOUBLE PRECISION,
    tiempo_estimado INTEGER,
    costo_final DOUBLE PRECISION,
    tiempo_real INTEGER,
    fecha_creacion TIMESTAMP,
    origen_direccion VARCHAR(255),
    origen_latitud VARCHAR(50),
    origen_longitud VARCHAR(50),
    destino_direccion VARCHAR(255),
    destino_latitud VARCHAR(50),
    destino_longitud VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS ruta (
    id_ruta SERIAL PRIMARY KEY,
    id_solicitud INTEGER REFERENCES solicitud(id_solicitud),
    cantidad_tramos INTEGER,
    cantidad_depositos INTEGER
);

CREATE TABLE IF NOT EXISTS tramo (
    id_tramo SERIAL PRIMARY KEY,
    id_ruta INTEGER REFERENCES ruta(id_ruta),
    id_camion INTEGER,
    estado_tramo VARCHAR(50),
    tipo VARCHAR(50), -- origen-deposito, deposito-deposito, deposito-destino, origen-destino
    origen_direccion VARCHAR(255),
    origen_latitud VARCHAR(50),
    origen_longitud VARCHAR(50),
    destino_direccion VARCHAR(255),
    destino_latitud VARCHAR(50),
    destino_longitud VARCHAR(50),
    costo_aproximado DOUBLE PRECISION,
    costo_real DOUBLE PRECISION,
    fecha_hora_inicio TIMESTAMP,
    fecha_hora_fin TIMESTAMP,
    distancia_estimada DOUBLE PRECISION
);

-- Insertar tarifas (valores base del sistema)
INSERT INTO tarifa (descripcion, valor, tipo) VALUES 
('Cargo de gestión por tramo', 5000.0, 'FIJA'),
('Costo base por km', 500.0, 'VARIABLE'),
('Combustible por litro', 1000.0, 'VARIABLE'),
('Costo diario depósito', 8000.0, 'FIJA'),
('Seguro por km', 250.0, 'VARIABLE'),
('Peaje promedio', 1500.0, 'FIJA'),
('Carga/Descarga', 3000.0, 'FIJA'),
('Mantenimiento preventivo', 2000.0, 'VARIABLE'),
('Horas extra conductor', 4000.0, 'VARIABLE'),
('Documentación y trámites', 1200.0, 'FIJA');

-- Insertar depósitos estratégicos en Argentina
INSERT INTO deposito (nombre, direccion, direccion_latitud, direccion_longitud, costo_estadia_diario) VALUES
('Depósito Central Buenos Aires', 'Av. Corrientes 1234, CABA, Argentina', '-34.6037', '-58.3816', 12000.0),
('Logística Córdoba Norte', 'Av. Colón 5678, Córdoba, Argentina', '-31.4201', '-64.1888', 8500.0),
('Terminal Rosario', 'Bv. Oroño 9012, Rosario, Argentina', '-32.9442', '-60.6505', 9200.0),
('Hub Mendoza Oeste', 'Av. San Martín 3456, Mendoza, Argentina', '-32.8895', '-68.8458', 7800.0),
('Distribuidora Tucumán', 'Av. Independencia 7890, Tucumán, Argentina', '-26.8083', '-65.2176', 6900.0),
('Centro Logístico Mar del Plata', 'Av. Independencia 2345, Mar del Plata, Argentina', '-38.0055', '-57.5426', 8800.0),
('Depósito Bahía Blanca', 'Av. Alem 6789, Bahía Blanca, Argentina', '-38.7183', '-62.2663', 7200.0),
('Terminal Salta', 'Av. Bolivia 1357, Salta, Argentina', '-24.7821', '-65.4232', 6500.0),
('Logística Neuquén', 'Av. Argentina 2468, Neuquén, Argentina', '-38.9516', '-68.0591', 7600.0),
('Hub Patagónico Comodoro', 'Av. Rivadavia 9753, Comodoro Rivadavia, Argentina', '-45.8667', '-67.5000', 8100.0);

-- Insertar solicitudes de ejemplo
INSERT INTO solicitud (id_cliente, id_contenedor, estado, costo_estimado, tiempo_estimado, costo_final, tiempo_real, fecha_creacion, origen_direccion, origen_latitud, origen_longitud, destino_direccion, destino_latitud, destino_longitud) VALUES
(1, 1, 'ENTREGADA', 45000.0, 480, 52000.0, 520, '2024-01-15 08:30:00', 'Puerto de Buenos Aires, CABA', '-34.6118', '-58.3960', 'Terminal Córdoba, Córdoba', '-31.4201', '-64.1888'),
(2, 2, 'EN_TRANSITO', 38000.0, 360, NULL, NULL, '2024-01-20 14:15:00', 'Av. Corrientes 1234, CABA', '-34.6037', '-58.3816', 'Bv. Oroño 9012, Rosario', '-32.9442', '-60.6505'),
(3, 3, 'PROGRAMADA', 62000.0, 720, NULL, NULL, '2024-01-22 09:45:00', 'Centro Rosario', '-32.9442', '-60.6505', 'Av. San Martín 3456, Mendoza', '-32.8895', '-68.8458'),
(1, 4, 'ENTREGADA', 28000.0, 240, 31500.0, 265, '2024-01-18 11:20:00', 'Depósito CABA', '-34.6037', '-58.3816', 'Terminal La Plata', '-34.9215', '-57.9545'),
(4, 5, 'BORRADOR', 75000.0, 960, NULL, NULL, '2024-01-25 16:30:00', 'Puerto Buenos Aires', '-34.6118', '-58.3960', 'Terminal Tucumán', '-26.8083', '-65.2176'),
(2, 6, 'ENTREGADA', 43000.0, 420, 48200.0, 445, '2024-01-12 07:45:00', 'Córdoba Centro', '-31.4201', '-64.1888', 'Mar del Plata Puerto', '-38.0055', '-57.5426'),
(3, 7, 'EN_TRANSITO', 39000.0, 380, NULL, NULL, '2024-01-23 13:10:00', 'Rosario Terminal', '-32.9442', '-60.6505', 'Bahía Blanca Centro', '-38.7183', '-62.2663'),
(5, 8, 'PROGRAMADA', 58000.0, 600, NULL, NULL, '2024-01-24 10:30:00', 'Mendoza Logística', '-32.8895', '-68.8458', 'Salta Terminal', '-24.7821', '-65.4232'),
(4, 9, 'ENTREGADA', 67000.0, 840, 72500.0, 880, '2024-01-10 12:15:00', 'Buenos Aires Centro', '-34.6037', '-58.3816', 'Neuquén Distribución', '-38.9516', '-68.0591'),
(1, 10, 'EN_TRANSITO', 81000.0, 1020, NULL, NULL, '2024-01-26 08:00:00', 'Terminal CABA', '-34.6037', '-58.3816', 'Comodoro Rivadavia Hub', '-45.8667', '-67.5000');

-- Insertar rutas asociadas a las solicitudes
INSERT INTO ruta (id_solicitud, cantidad_tramos, cantidad_depositos) VALUES
(1, 2, 1),
(2, 1, 0),
(3, 3, 2),
(4, 1, 0),
(5, 4, 2),
(6, 2, 1),
(7, 2, 1),
(8, 3, 1),
(9, 3, 2),
(10, 4, 3);

-- Insertar tramos detallados para cada ruta
-- Ruta 1 (Buenos Aires → Córdoba)
INSERT INTO tramo (id_ruta, id_camion, estado_tramo, tipo, origen_direccion, origen_latitud, origen_longitud, destino_direccion, destino_latitud, destino_longitud, costo_aproximado, costo_real, fecha_hora_inicio, fecha_hora_fin, distancia_estimada) VALUES
(1, 1, 'COMPLETADO', 'origen-deposito', 'Puerto de Buenos Aires, CABA', '-34.6118', '-58.3960', 'Depósito Rosario', '-32.9442', '-60.6505', 22000.0, 25500.0, '2024-01-15 08:30:00', '2024-01-15 12:15:00', 298.0),
(1, 1, 'COMPLETADO', 'deposito-destino', 'Depósito Rosario', '-32.9442', '-60.6505', 'Terminal Córdoba', '-31.4201', '-64.1888', 23000.0, 26500.0, '2024-01-15 13:00:00', '2024-01-15 17:20:00', 318.0);

-- Ruta 2 (CABA → Rosario)
INSERT INTO tramo (id_ruta, id_camion, estado_tramo, tipo, origen_direccion, origen_latitud, origen_longitud, destino_direccion, destino_latitud, destino_longitud, costo_aproximado, costo_real, fecha_hora_inicio, fecha_hora_fin, distancia_estimada) VALUES
(2, 2, 'EN_CURSO', 'origen-destino', 'Av. Corrientes 1234, CABA', '-34.6037', '-58.3816', 'Bv. Oroño 9012, Rosario', '-32.9442', '-60.6505', 38000.0, NULL, '2024-01-20 14:15:00', NULL, 298.0);

-- Ruta 3 (Rosario → Mendoza)
INSERT INTO tramo (id_ruta, id_camion, estado_tramo, tipo, origen_direccion, origen_latitud, origen_longitud, destino_direccion, destino_latitud, destino_longitud, costo_aproximado, costo_real, fecha_hora_inicio, fecha_hora_fin, distancia_estimada) VALUES
(3, 3, 'PROGRAMADO', 'origen-deposito', 'Centro Rosario', '-32.9442', '-60.6505', 'Depósito Córdoba Norte', '-31.4201', '-64.1888', 18000.0, NULL, NULL, NULL, 318.0),
(3, 3, 'PROGRAMADO', 'deposito-deposito', 'Depósito Córdoba Norte', '-31.4201', '-64.1888', 'Hub Villa María', '-32.4075', '-63.2409', 15000.0, NULL, NULL, NULL, 145.0),
(3, 3, 'PROGRAMADO', 'deposito-destino', 'Hub Villa María', '-32.4075', '-63.2409', 'Av. San Martín 3456, Mendoza', '-32.8895', '-68.8458', 29000.0, NULL, NULL, NULL, 387.0);

-- Ruta 4 (CABA → La Plata)
INSERT INTO tramo (id_ruta, id_camion, estado_tramo, origen_direccion, origen_latitud, origen_longitud, destino_direccion, destino_latitud, destino_longitud, costo_aproximado, costo_real, fecha_hora_inicio, fecha_hora_fin, distancia_estimada) VALUES
(4, 4, 'COMPLETADO', 'Depósito CABA', '-34.6037', '-58.3816', 'Terminal La Plata', '-34.9215', '-57.9545', 28000.0, 31500.0, '2024-01-18 11:20:00', '2024-01-18 15:45:00', 56.0);

-- Ruta 5 (Buenos Aires → Tucumán)
INSERT INTO tramo (id_ruta, id_camion, estado_tramo, origen_direccion, origen_latitud, origen_longitud, destino_direccion, destino_latitud, destino_longitud, costo_aproximado, costo_real, fecha_hora_inicio, fecha_hora_fin, distancia_estimada) VALUES
(5, 5, 'PROGRAMADO', 'Puerto Buenos Aires', '-34.6118', '-58.3960', 'Depósito Rosario', '-32.9442', '-60.6505', 18000.0, NULL, NULL, NULL, 298.0),
(5, 5, 'PROGRAMADO', 'Depósito Rosario', '-32.9442', '-60.6505', 'Terminal Córdoba', '-31.4201', '-64.1888', 19000.0, NULL, NULL, NULL, 318.0),
(5, 5, 'PROGRAMADO', 'Terminal Córdoba', '-31.4201', '-64.1888', 'Hub Santiago del Estero', '-27.7951', '-64.2615', 20000.0, NULL, NULL, NULL, 385.0),
(5, 5, 'PROGRAMADO', 'Hub Santiago del Estero', '-27.7951', '-64.2615', 'Terminal Tucumán', '-26.8083', '-65.2176', 18000.0, NULL, NULL, NULL, 145.0);

-- Continuar con más tramos para las rutas 6-10 de manera similar
INSERT INTO tramo (id_ruta, id_camion, estado_tramo, origen_direccion, origen_latitud, origen_longitud, destino_direccion, destino_latitud, destino_longitud, costo_aproximado, costo_real, fecha_hora_inicio, fecha_hora_fin, distancia_estimada) VALUES
(6, 6, 'COMPLETADO', 'Córdoba Centro', '-31.4201', '-64.1888', 'Hub Santa Fe', '-31.6333', '-60.7000', 21000.0, 23100.0, '2024-01-12 07:45:00', '2024-01-12 11:30:00', 287.0),
(6, 6, 'COMPLETADO', 'Hub Santa Fe', '-31.6333', '-60.7000', 'Mar del Plata Puerto', '-38.0055', '-57.5426', 22000.0, 25100.0, '2024-01-12 12:15:00', '2024-01-12 18:25:00', 456.0);

INSERT INTO tramo (id_ruta, id_camion, estado_tramo, origen_direccion, origen_latitud, origen_longitud, destino_direccion, destino_latitud, destino_longitud, costo_aproximado, costo_real, fecha_hora_inicio, fecha_hora_fin, distancia_estimada) VALUES
(7, 7, 'EN_CURSO', 'Rosario Terminal', '-32.9442', '-60.6505', 'Hub Pergamino', '-33.8951', '-60.5734', 18000.0, NULL, '2024-01-23 13:10:00', NULL, 187.0),
(7, 7, 'PROGRAMADO', 'Hub Pergamino', '-33.8951', '-60.5734', 'Bahía Blanca Centro', '-38.7183', '-62.2663', 21000.0, NULL, NULL, NULL, 398.0);

INSERT INTO tramo (id_ruta, id_camion, estado_tramo, origen_direccion, origen_latitud, origen_longitud, destino_direccion, destino_latitud, destino_longitud, costo_aproximado, costo_real, fecha_hora_inicio, fecha_hora_fin, distancia_estimada) VALUES
(8, 8, 'PROGRAMADO', 'Mendoza Logística', '-32.8895', '-68.8458', 'Hub San Juan', '-31.5375', '-68.5364', 19000.0, NULL, NULL, NULL, 165.0),
(8, 8, 'PROGRAMADO', 'Hub San Juan', '-31.5375', '-68.5364', 'Terminal Catamarca', '-28.4696', '-65.7852', 20000.0, NULL, NULL, NULL, 387.0),
(8, 8, 'PROGRAMADO', 'Terminal Catamarca', '-28.4696', '-65.7852', 'Salta Terminal', '-24.7821', '-65.4232', 19000.0, NULL, NULL, NULL, 412.0);

INSERT INTO tramo (id_ruta, id_camion, estado_tramo, origen_direccion, origen_latitud, origen_longitud, destino_direccion, destino_latitud, destino_longitud, costo_aproximado, costo_real, fecha_hora_inicio, fecha_hora_fin, distancia_estimada) VALUES
(9, 9, 'COMPLETADO', 'Buenos Aires Centro', '-34.6037', '-58.3816', 'Terminal Santa Rosa', '-36.6167', '-64.2833', 23000.0, 25200.0, '2024-01-10 12:15:00', '2024-01-10 18:30:00', 342.0),
(9, 9, 'COMPLETADO', 'Terminal Santa Rosa', '-36.6167', '-64.2833', 'Hub General Pico', '-35.6564', '-63.7567', 22000.0, 23800.0, '2024-01-10 19:15:00', '2024-01-10 22:45:00', 198.0),
(9, 9, 'COMPLETADO', 'Hub General Pico', '-35.6564', '-63.7567', 'Neuquén Distribución', '-38.9516', '-68.0591', 22000.0, 23500.0, '2024-01-11 08:00:00', '2024-01-11 14:40:00', 387.0);

INSERT INTO tramo (id_ruta, id_camion, estado_tramo, origen_direccion, origen_latitud, origen_longitud, destino_direccion, destino_latitud, destino_longitud, costo_aproximado, costo_real, fecha_hora_inicio, fecha_hora_fin, distancia_estimada) VALUES
(10, 10, 'EN_CURSO', 'Terminal CABA', '-34.6037', '-58.3816', 'Hub Bahía Blanca', '-38.7183', '-62.2663', 20000.0, NULL, '2024-01-26 08:00:00', NULL, 563.0),
(10, 10, 'PROGRAMADO', 'Hub Bahía Blanca', '-38.7183', '-62.2663', 'Terminal Viedma', '-40.8135', '-62.9967', 21000.0, NULL, NULL, NULL, 287.0),
(10, 10, 'PROGRAMADO', 'Terminal Viedma', '-40.8135', '-62.9967', 'Hub Puerto Madryn', '-42.7692', '-65.0386', 20000.0, NULL, NULL, NULL, 298.0),
(10, 10, 'PROGRAMADO', 'Hub Puerto Madryn', '-42.7692', '-65.0386', 'Comodoro Rivadavia Hub', '-45.8667', '-67.5000', 20000.0, NULL, NULL, NULL, 387.0);
