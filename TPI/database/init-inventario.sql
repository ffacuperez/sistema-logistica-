-- ============================================
-- SCRIPT DE INICIALIZACIÓN - MS_INVENTARIO
-- ============================================

-- Crear tablas si no existen
CREATE TABLE IF NOT EXISTS cliente (
    id_cliente SERIAL PRIMARY KEY,
    nombre VARCHAR(255),
    telefono VARCHAR(50),
    email VARCHAR(255),
    direccion VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS camion (
    id_camion SERIAL PRIMARY KEY,
    dominio VARCHAR(20),
    nombre_transportista VARCHAR(255),
    telefono VARCHAR(50),
    capacidad_peso DECIMAL(10,2),
    capacidad_volumen DECIMAL(10,2),
    consumo_combustible DECIMAL(10,2),
    costo_km DECIMAL(10,2),
    disponible BOOLEAN
);

CREATE TABLE IF NOT EXISTS contenedor (
    id_contenedor SERIAL PRIMARY KEY,
    peso DECIMAL(10,2),
    volumen DECIMAL(10,2),
    estado VARCHAR(50),
    id_cliente INTEGER REFERENCES cliente(id_cliente)
);

-- Insertar clientes
INSERT INTO cliente (nombre, telefono, email, direccion) VALUES
('Transportes González S.A.', '+54-11-4567-8901', 'info@gonzaleztransporte.com.ar', 'Av. Rivadavia 1234, CABA, Buenos Aires'),
('Logística del Sur Ltd.', '+54-341-234-5678', 'contacto@logisticasur.com.ar', 'Bv. Oroño 567, Rosario, Santa Fe'),
('Mercosur Distribución', '+54-351-345-6789', 'ventas@mercosurdist.com.ar', 'Av. Colón 890, Córdoba Capital'),
('Patagonia Freight Co.', '+54-299-456-7890', 'admin@patagoniafreight.com.ar', 'Av. Argentina 123, Neuquén Capital'),
('Cuyana Logistics', '+54-261-567-8901', 'operaciones@cuyanalog.com.ar', 'San Martín 456, Mendoza Capital'),
('Norte Grande Cargas', '+54-381-678-9012', 'info@nortegrande.com.ar', 'Av. Independencia 789, San Miguel de Tucumán'),
('Atlántico Transportes', '+54-223-789-0123', 'servicios@atlanticotrans.com.ar', 'Av. Independencia 321, Mar del Plata'),
('Pampa Express', '+54-2954-890-1234', 'contacto@pampaexpress.com.ar', 'Av. San Martín 654, Santa Rosa, La Pampa'),
('Litoral Cargas S.R.L.', '+54-3752-901-2345', 'admin@litoralcargas.com.ar', 'Av. Quaranta 987, Posadas, Misiones'),
('Andina Logística', '+54-387-012-3456', 'info@andinalogistica.com.ar', 'Av. Bolivia 147, Salta Capital');

-- Insertar camiones con datos realistas
INSERT INTO camion (dominio, nombre_transportista, telefono, capacidad_peso, capacidad_volumen, consumo_combustible, costo_km, disponible) VALUES
('AB123CD', 'Carlos Rodriguez', '+54-11-15-2345-6789', 24000.00, 85.50, 0.35, 450.00, true),
('EF456GH', 'María González', '+54-341-15-3456-7890', 18000.00, 62.30, 0.28, 380.00, true),
('IJ789KL', 'Roberto Silva', '+54-351-15-4567-8901', 32000.00, 120.80, 0.42, 520.00, false),
('MN012OP', 'Ana Martínez', '+54-261-15-5678-9012', 20000.00, 74.20, 0.31, 420.00, true),
('QR345ST', 'Diego Fernández', '+54-299-15-6789-0123', 28000.00, 95.60, 0.38, 480.00, true),
('UV678WX', 'Laura Pérez', '+54-381-15-7890-1234', 22000.00, 78.90, 0.33, 460.00, false),
('YZ901AB', 'Javier López', '+54-223-15-8901-2345', 26000.00, 89.40, 0.36, 500.00, true),
('CD234EF', 'Silvia Castro', '+54-2954-15-9012-3456', 16000.00, 58.70, 0.26, 360.00, true),
('GH567IJ', 'Miguel Torres', '+54-3752-15-0123-4567', 30000.00, 110.30, 0.40, 550.00, true),
('KL890MN', 'Patricia Ruiz', '+54-387-15-1234-5678', 24000.00, 82.10, 0.34, 440.00, false);

-- Insertar contenedores asociados a clientes
INSERT INTO contenedor (peso, volumen, estado, id_cliente) VALUES
(15500.75, 45.30, 'disponible', 1),
(8200.50, 28.90, 'en_transito', 2),
(22000.00, 78.50, 'disponible', 3),
(12800.25, 38.20, 'entregado', 1),
(18600.80, 65.70, 'disponible', 4),
(9500.30, 32.10, 'en_transito', 2),
(25000.00, 89.40, 'disponible', 5),
(14200.60, 48.80, 'mantenimiento', 3),
(21500.90, 72.60, 'disponible', 6),
(11000.40, 35.50, 'en_transito', 4),
(19800.75, 68.20, 'disponible', 7),
(7300.25, 24.70, 'entregado', 5),
(16700.50, 55.90, 'disponible', 8),
(23400.80, 81.30, 'en_transito', 6),
(13100.30, 42.40, 'disponible', 9),
(20200.60, 70.10, 'disponible', 7),
(10500.90, 36.80, 'mantenimiento', 8),
(17800.40, 59.50, 'disponible', 10),
(24600.75, 84.20, 'en_transito', 9),
(12400.25, 40.60, 'disponible', 10);

-- Agregar más contenedores para tener suficientes datos de prueba
INSERT INTO contenedor (peso, volumen, estado, id_cliente) VALUES
(8800.50, 30.20, 'disponible', 1),
(14500.75, 50.80, 'en_transito', 2),
(19200.30, 66.40, 'disponible', 3),
(6700.80, 22.90, 'entregado', 4),
(21800.60, 75.30, 'disponible', 5),
(15200.40, 52.70, 'mantenimiento', 6),
(9900.25, 34.10, 'disponible', 7),
(26500.90, 92.60, 'en_transito', 8),
(11800.75, 41.20, 'disponible', 9),
(18400.50, 63.80, 'entregado', 10);
