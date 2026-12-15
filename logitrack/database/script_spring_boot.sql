DROP DATABASE IF EXISTS logitrack_db;
CREATE DATABASE logitrack_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE logitrack_db;

CREATE TABLE ciudad (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL,
    departamento VARCHAR(80) NOT NULL,
    CONSTRAINT uk_ciudad UNIQUE (nombre, departamento)
);

CREATE TABLE categoria (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL UNIQUE
);

CREATE TABLE bodega (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    direccion VARCHAR(150) NOT NULL,
    capacidad INT NOT NULL,
    ciudad_id BIGINT NOT NULL,
    encargado_id BIGINT NULL,
    CONSTRAINT chk_bodega_capacidad CHECK (capacidad > 0),
    CONSTRAINT fk_bodega_ciudad FOREIGN KEY (ciudad_id) REFERENCES ciudad(id)
);

CREATE TABLE usuario (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    documento VARCHAR(20) NOT NULL UNIQUE,
    email VARCHAR(120) NOT NULL UNIQUE,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    rol VARCHAR(20) NOT NULL DEFAULT 'EMPLEADO',
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    bodega_id BIGINT NULL,
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_usuario_bodega FOREIGN KEY (bodega_id) REFERENCES bodega(id)
);

ALTER TABLE bodega
    ADD CONSTRAINT fk_bodega_encargado FOREIGN KEY (encargado_id) REFERENCES usuario(id) ON DELETE SET NULL;

CREATE TABLE producto (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sku VARCHAR(30) NOT NULL UNIQUE,
    nombre VARCHAR(120) NOT NULL,
    precio DECIMAL(12,2) NOT NULL,
    categoria_id BIGINT NOT NULL,
    CONSTRAINT chk_producto_precio CHECK (precio >= 0),
    CONSTRAINT fk_producto_categoria FOREIGN KEY (categoria_id) REFERENCES categoria(id)
);

CREATE TABLE inventario_bodega (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    bodega_id BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    cantidad INT NOT NULL DEFAULT 0,
    CONSTRAINT uk_inventario UNIQUE (bodega_id, producto_id),
    CONSTRAINT chk_inventario_cantidad CHECK (cantidad >= 0),
    CONSTRAINT fk_inventario_bodega FOREIGN KEY (bodega_id) REFERENCES bodega(id),
    CONSTRAINT fk_inventario_producto FOREIGN KEY (producto_id) REFERENCES producto(id)
);

CREATE TABLE movimiento (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    tipo VARCHAR(20) NOT NULL,
    usuario_id BIGINT NOT NULL,
    bodega_origen_id BIGINT NULL,
    bodega_destino_id BIGINT NULL,
    observacion VARCHAR(255) NULL,
    CONSTRAINT fk_movimiento_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id),
    CONSTRAINT fk_movimiento_origen FOREIGN KEY (bodega_origen_id) REFERENCES bodega(id),
    CONSTRAINT fk_movimiento_destino FOREIGN KEY (bodega_destino_id) REFERENCES bodega(id),
    INDEX idx_movimiento_fecha (fecha)
);

CREATE TABLE detalle_movimiento (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    movimiento_id BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    cantidad INT NOT NULL,
    CONSTRAINT chk_detalle_cantidad CHECK (cantidad > 0),
    CONSTRAINT fk_detalle_movimiento FOREIGN KEY (movimiento_id) REFERENCES movimiento(id) ON DELETE CASCADE,
    CONSTRAINT fk_detalle_producto FOREIGN KEY (producto_id) REFERENCES producto(id)
);

CREATE TABLE auditoria (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tipo_operacion VARCHAR(10) NOT NULL,
    entidad VARCHAR(60) NOT NULL,
    entidad_id BIGINT NULL,
    usuario VARCHAR(50) NOT NULL,
    fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    valor_anterior JSON NULL,
    valor_nuevo JSON NULL,
    INDEX idx_auditoria_usuario (usuario),
    INDEX idx_auditoria_tipo (tipo_operacion)
);

-- DATOS DE PRUEBA
USE logitrack_db;

INSERT INTO ciudad (nombre, departamento) VALUES
('Bogotá', 'Cundinamarca'),
('Medellín', 'Antioquia'),
('Cali', 'Valle del Cauca'),
('Bucaramanga', 'Santander'),
('Barranquilla', 'Atlántico');

INSERT INTO categoria (nombre) VALUES
('Tecnología'), ('Ropa'), ('Hogar'), ('Maquillaje'), ('Alimentos');

INSERT INTO bodega (nombre, direccion, capacidad, ciudad_id) VALUES
('Bodega Central Bogotá', 'Cra 68 # 13-50', 5000, 1),
('Bodega Medellín', 'Cl 30 # 65-20', 3000, 2),
('Bodega Cali', 'Av 3N # 45-10', 2500, 3),
('Bodega Bucaramanga', 'Cra 15 # 45-30', 2000, 4),
('Bodega Barranquilla', 'Cl 72 # 46-15', 2500, 5);

INSERT INTO producto (sku, nombre, precio, categoria_id) VALUES
('TEC-001', 'Portátil Lenovo IdeaPad', 2899000, 1),
('TEC-002', 'Mouse inalámbrico', 59900, 1),
('ROP-001', 'Camiseta negra básica', 35000, 2),
('ROP-002', 'Jean clásico', 89900, 2),
('HOG-001', 'Juego de sábanas doble', 120000, 3),
('MAQ-001', 'Labial rojo mate', 28000, 4),
('MAQ-002', 'Base líquida', 65000, 4),
('ALI-001', 'Café molido 500 g', 18500, 5);

INSERT INTO inventario_bodega (bodega_id, producto_id, cantidad) VALUES
(1, 1, 25), (1, 2, 150), (1, 3, 300),
(2, 3, 120), (2, 4, 80),
(3, 5, 40), (3, 6, 8),
(4, 3, 50), (4, 6, 8), (4, 7, 5),
(5, 8, 200), (5, 2, 9);