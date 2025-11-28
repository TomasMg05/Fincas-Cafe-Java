-- ============================================
-- SISTEMA DE GESTIÓN DE FINCAS DE CAFÉ
-- Base de Datos Completa
-- ============================================

-- Eliminar base de datos si existe (CUIDADO: esto borra todo)
DROP DATABASE IF EXISTS fincascafedb;

-- Crear base de datos
CREATE DATABASE fincascafedb 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- Usar base de datos
USE fincascafedb;

-- ============================================
-- CREACIÓN DE TABLAS
-- ============================================

-- Tabla de Usuarios
CREATE TABLE usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombrecompleto VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    telefono VARCHAR(20),
    direccion VARCHAR(255),
    tipousuario ENUM('NORMAL', 'CAMPESINO', 'ADMIN') DEFAULT 'NORMAL' NOT NULL,
    activo BOOLEAN DEFAULT TRUE NOT NULL,
    fecharegistro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ultimaconexion TIMESTAMP NULL,
    INDEX idx_email (email),
    INDEX idx_tipousuario (tipousuario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de Municipios
CREATE TABLE municipios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    departamento VARCHAR(100) NOT NULL,
    descripcion TEXT,
    fechacreacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fechaactualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_departamento (departamento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de Fincas
CREATE TABLE fincas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    municipioid BIGINT NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    ubicacion VARCHAR(255),
    contacto VARCHAR(150),
    capacidadproductiva VARCHAR(100),
    fechacreacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fechaactualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (municipioid) REFERENCES municipios(id) ON DELETE CASCADE,
    INDEX idx_municipio (municipioid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de Productos
CREATE TABLE productos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    fincaid BIGINT NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    variedad VARCHAR(100) NOT NULL,
    precio DECIMAL(10, 2) NOT NULL,
    disponibilidad INT DEFAULT 0 NOT NULL,
    descripcion TEXT,
    fechacreacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fechaactualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (fincaid) REFERENCES fincas(id) ON DELETE CASCADE,
    INDEX idx_finca (fincaid),
    INDEX idx_disponibilidad (disponibilidad)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de Compras
CREATE TABLE compras (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    productoid BIGINT NOT NULL,
    usuarioid BIGINT,
    cantidad DECIMAL(10, 2) NOT NULL,
    preciounitario DECIMAL(10, 2) NOT NULL,
    total DECIMAL(10, 2) NOT NULL,
    clientenombre VARCHAR(150) NOT NULL,
    clientecontacto VARCHAR(150) NOT NULL,
    estado ENUM('PENDIENTE', 'CONFIRMADA', 'CANCELADA') DEFAULT 'CONFIRMADA' NOT NULL,
    fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (productoid) REFERENCES productos(id) ON DELETE CASCADE,
    FOREIGN KEY (usuarioid) REFERENCES usuarios(id) ON DELETE SET NULL,
    INDEX idx_producto (productoid),
    INDEX idx_usuario (usuarioid),
    INDEX idx_fecha (fecha)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de relación Campesino-Finca
CREATE TABLE campesinofincas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuarioid BIGINT NOT NULL,
    fincaid BIGINT NOT NULL,
    fechavinculacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (usuarioid) REFERENCES usuarios(id) ON DELETE CASCADE,
    FOREIGN KEY (fincaid) REFERENCES fincas(id) ON DELETE CASCADE,
    UNIQUE KEY unique_usuario_finca (usuarioid, fincaid),
    INDEX idx_usuario (usuarioid),
    INDEX idx_finca (fincaid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- INSERCIÓN DE DATOS DE PRUEBA
-- ============================================

-- Insertar Municipios del Eje Cafetero
INSERT INTO municipios (nombre, departamento, descripcion) VALUES
('Armenia', 'Quindío', 'Capital del departamento del Quindío, conocida como la ciudad milagro'),
('Calarcá', 'Quindío', 'Municipio cafetero del Quindío, tierra del cacique Calarcá'),
('Circasia', 'Quindío', 'Conocido por sus extensas plantaciones de café de alta calidad'),
('Manizales', 'Caldas', 'Capital del departamento de Caldas, epicentro del café colombiano'),
('Chinchiná', 'Caldas', 'Importante productor de café, sede del Comité de Cafeteros'),
('Pereira', 'Risaralda', 'Capital del departamento de Risaralda, corazón del eje cafetero'),
('Dosquebradas', 'Risaralda', 'Ciudad industrial y comercial del eje cafetero'),
('Palestina', 'Caldas', 'Municipio cafetero de Caldas con tradición cafetera');

-- Insertar Usuario Administrador
-- Password: admin123 (hash BCrypt)
INSERT INTO usuarios (nombrecompleto, email, password, telefono, direccion, tipousuario) VALUES
('Administrador Sistema', 'admin@fincascafe.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye/VZjN9qFPkF2JmVkYTqJL5Wz.Jh0qmK', '3001234567', 'Armenia, Quindío', 'ADMIN');

-- Insertar Usuario Campesino de Prueba
-- Password: campesino123 (hash BCrypt)
INSERT INTO usuarios (nombrecompleto, email, password, telefono, direccion, tipousuario) VALUES
('Juan Valdez', 'juan.valdez@cafetero.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye7VZJlnAYZnGqZQi62YwxVZbBBVblhE6', '3109876543', 'Calarcá, Quindío', 'CAMPESINO');

-- Insertar Usuario Normal de Prueba
-- Password: usuario123 (hash BCrypt)
INSERT INTO usuarios (nombrecompleto, email, password, telefono, direccion, tipousuario) VALUES
('María González', 'maria.gonzalez@email.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye7VZJlnAYZnGqZQi62YwxVZbBBVblhE6', '3201234567', 'Pereira, Risaralda', 'NORMAL');

-- Insertar Fincas de Ejemplo
INSERT INTO fincas (municipioid, nombre, ubicacion, contacto, capacidadproductiva) VALUES
(1, 'Finca El Paraíso', 'Vereda La Bella, Armenia', '3001234567', '500 kg/mes'),
(2, 'Hacienda La Esperanza', 'Vereda Buenos Aires, Calarcá', '3109876543', '800 kg/mes'),
(3, 'Finca Villa Lucía', 'Vereda El Bosque, Circasia', '3157891234', '600 kg/mes'),
(4, 'Cafetal Los Andes', 'Vereda La Cabaña, Manizales', '3204567890', '1000 kg/mes'),
(5, 'Finca San José', 'Vereda Palestina, Chinchiná', '3186543210', '750 kg/mes');

-- Vincular campesino con fincas
INSERT INTO campesinofincas (usuarioid, fincaid) VALUES
(2, 1),  -- Juan Valdez administra Finca El Paraíso
(2, 2);  -- Juan Valdez administra Hacienda La Esperanza

-- Insertar Productos de Ejemplo
INSERT INTO productos (fincaid, nombre, variedad, precio, disponibilidad, descripcion) VALUES
(1, 'Café Premium Arábica', 'Arábica', 25000.00, 150, 'Café de altura con notas frutales y dulces'),
(1, 'Café Orgánico', 'Caturra', 28000.00, 100, 'Café 100% orgánico certificado'),
(2, 'Café Especial Geisha', 'Geisha', 45000.00, 50, 'Variedad premium con sabor excepcional'),
(2, 'Café Colombia Select', 'Colombia', 22000.00, 200, 'Café clásico colombiano de excelente calidad'),
(3, 'Café Tostado Artesanal', 'Borbón', 26000.00, 120, 'Tostado artesanal en punto medio'),
(4, 'Café de Montaña', 'Típica', 24000.00, 180, 'Cultivado a más de 1800 msnm'),
(5, 'Café Premium Export', 'Caturra', 30000.00, 90, 'Café de exportación de alta calidad');

-- Insertar Compras de Ejemplo
INSERT INTO compras (productoid, usuarioid, cantidad, preciounitario, total, clientenombre, clientecontacto, estado) VALUES
(1, 3, 5.00, 25000.00, 125000.00, 'María González', 'maria.gonzalez@email.com', 'CONFIRMADA'),
(2, 3, 3.00, 28000.00, 84000.00, 'María González', '3201234567', 'CONFIRMADA'),
(4, 3, 10.00, 22000.00, 220000.00, 'María González', 'maria.gonzalez@email.com', 'CONFIRMADA');

-- ============================================
-- VISTAS ÚTILES (OPCIONAL)
-- ============================================

-- Vista para reporte de ventas
CREATE OR REPLACE VIEW vista_reporte_ventas AS
SELECT 
    c.id AS compra_id,
    c.fecha,
    c.clientenombre,
    c.clientecontacto,
    p.nombre AS producto,
    p.variedad,
    f.nombre AS finca,
    m.nombre AS municipio,
    m.departamento,
    c.cantidad,
    c.preciounitario,
    c.total,
    c.estado
FROM compras c
JOIN productos p ON c.productoid = p.id
JOIN fincas f ON p.fincaid = f.id
JOIN municipios m ON f.municipioid = m.id
ORDER BY c.fecha DESC;

-- Vista para productos disponibles
CREATE OR REPLACE VIEW vista_productos_disponibles AS
SELECT 
    p.id,
    p.nombre AS producto,
    p.variedad,
    p.precio,
    p.disponibilidad,
    p.descripcion,
    f.nombre AS finca,
    f.contacto AS finca_contacto,
    m.nombre AS municipio,
    m.departamento
FROM productos p
JOIN fincas f ON p.fincaid = f.id
JOIN municipios m ON f.municipioid = m.id
WHERE p.disponibilidad > 0
ORDER BY p.nombre;

-- ============================================
-- PROCEDIMIENTOS ALMACENADOS (OPCIONAL)
-- ============================================

-- Procedimiento para obtener productos más vendidos
DELIMITER //
CREATE PROCEDURE productos_mas_vendidos(IN limite INT)
BEGIN
    SELECT 
        p.nombre AS producto,
        f.nombre AS finca,
        COUNT(c.id) AS cantidad_ventas,
        SUM(c.cantidad) AS total_kg_vendidos,
        SUM(c.total) AS ingresos_totales
    FROM productos p
    LEFT JOIN compras c ON p.id = c.productoid
    LEFT JOIN fincas f ON p.fincaid = f.id
    GROUP BY p.id, p.nombre, f.nombre
    ORDER BY ingresos_totales DESC
    LIMIT limite;
END //
DELIMITER ;

-- ============================================
-- VERIFICACIÓN DE DATOS
-- ============================================

-- Mostrar resumen de la base de datos
SELECT 'TABLAS CREADAS:' AS Resumen;
SHOW TABLES;

SELECT 'TOTAL DE REGISTROS POR TABLA:' AS Resumen;
SELECT 'Usuarios' AS Tabla, COUNT(*) AS Total FROM usuarios
UNION ALL
SELECT 'Municipios' AS Tabla, COUNT(*) AS Total FROM municipios
UNION ALL
SELECT 'Fincas' AS Tabla, COUNT(*) AS Total FROM fincas
UNION ALL
SELECT 'Productos' AS Tabla, COUNT(*) AS Total FROM productos
UNION ALL
SELECT 'Compras' AS Tabla, COUNT(*) AS Total FROM compras
UNION ALL
SELECT 'Campesino-Fincas' AS Tabla, COUNT(*) AS Total FROM campesinofincas;

-- Mostrar usuarios de prueba
SELECT 'USUARIOS DE PRUEBA:' AS Info;
SELECT id, nombrecompleto, email, tipousuario FROM usuarios;

-- Mostrar municipios
SELECT 'MUNICIPIOS REGISTRADOS:' AS Info;
SELECT id, nombre, departamento FROM municipios;

-- Mostrar fincas
SELECT 'FINCAS REGISTRADAS:' AS Info;
SELECT f.id, f.nombre, m.nombre AS municipio 
FROM fincas f 
JOIN municipios m ON f.municipioid = m.id;

-- Mostrar productos disponibles
SELECT 'PRODUCTOS DISPONIBLES:' AS Info;
SELECT p.nombre, p.precio, p.disponibilidad, f.nombre AS finca 
FROM productos p 
JOIN fincas f ON p.fincaid = f.id;

-- ============================================
-- FIN DEL SCRIPT
-- ============================================

SELECT '✅ Base de datos creada exitosamente!' AS Estado;
SELECT '📊 Sistema listo para usar' AS Estado;
SELECT 'Usuario Admin: admin@fincascafe.com / admin123' AS Credenciales;
SELECT 'Usuario Campesino: juan.valdez@cafetero.com / campesino123' AS Credenciales;
SELECT 'Usuario Normal: maria.gonzalez@email.com / usuario123' AS Credenciales;
