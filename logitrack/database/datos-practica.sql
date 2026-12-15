USE logitrack_db;

INSERT IGNORE INTO usuario (nombre, documento, email, username, password, rol, estado, bodega_id)
SELECT d.nombre, d.documento, d.email, d.username, '$2a$10$OaXpLvCBC43YqwwkybMkHOclvEi24jlvqMA4BJEiqhNmK02iTWj/W', 'EMPLEADO', d.estado, b.id
FROM (
    SELECT 'Andrés Rojas' AS nombre, '1012345678' AS documento, 'andres.rojas@logitrack.com' AS email, 'andres.rojas' AS username, 'ACEPTADO' AS estado, 'Bodega Central Bogotá' AS bodega
    UNION ALL SELECT 'Daniela Castro', '1013456789', 'daniela.castro@logitrack.com', 'daniela.castro', 'ACEPTADO', 'Bodega Central Bogotá'
    UNION ALL SELECT 'Valentina Díaz', '1023456789', 'valentina.diaz@logitrack.com', 'valentina.diaz', 'ACEPTADO', 'Bodega Medellín'
    UNION ALL SELECT 'Felipe Torres', '1024567890', 'felipe.torres@logitrack.com', 'felipe.torres', 'DESPEDIDO', 'Bodega Medellín'
    UNION ALL SELECT 'Julián Mora', '1034567890', 'julian.mora@logitrack.com', 'julian.mora', 'ACEPTADO', 'Bodega Cali'
    UNION ALL SELECT 'Mateo Gómez', '1035678901', 'mateo.gomez@logitrack.com', 'mateo.gomez', 'PENDIENTE', 'Bodega Cali'
    UNION ALL SELECT 'Camila Pérez', '1098123456', 'camila.perez@logitrack.com', 'camila.perez', 'ACEPTADO', 'Bodega Bucaramanga'
    UNION ALL SELECT 'Mariana López', '1098234567', 'mariana.lopez@logitrack.com', 'mariana.lopez', 'PENDIENTE', 'Bodega Bucaramanga'
    UNION ALL SELECT 'Santiago Ruiz', '1045678901', 'santiago.ruiz@logitrack.com', 'santiago.ruiz', 'ACEPTADO', 'Bodega Barranquilla'
) d
JOIN bodega b ON b.nombre = d.bodega;

UPDATE bodega SET encargado_id = (SELECT id FROM (SELECT id FROM usuario WHERE username = 'andres.rojas') u) WHERE nombre = 'Bodega Central Bogotá';
UPDATE bodega SET encargado_id = (SELECT id FROM (SELECT id FROM usuario WHERE username = 'valentina.diaz') u) WHERE nombre = 'Bodega Medellín';
UPDATE bodega SET encargado_id = (SELECT id FROM (SELECT id FROM usuario WHERE username = 'julian.mora') u) WHERE nombre = 'Bodega Cali';
UPDATE bodega SET encargado_id = (SELECT id FROM (SELECT id FROM usuario WHERE username = 'camila.perez') u) WHERE nombre = 'Bodega Bucaramanga';
UPDATE bodega SET encargado_id = (SELECT id FROM (SELECT id FROM usuario WHERE username = 'santiago.ruiz') u) WHERE nombre = 'Bodega Barranquilla';

INSERT IGNORE INTO producto (sku, nombre, precio, categoria_id)
SELECT n.sku, n.nombre, n.precio, c.id
FROM (
    SELECT 'TEC-003' AS sku, 'Audífonos Bluetooth' AS nombre, 129900 AS precio, 'Tecnología' AS categoria
    UNION ALL SELECT 'TEC-004', 'Teclado mecánico', 219000, 'Tecnología'
    UNION ALL SELECT 'TEC-005', 'Monitor 24 pulgadas', 699000, 'Tecnología'
    UNION ALL SELECT 'TEC-006', 'Cargador USB-C', 45000, 'Tecnología'
    UNION ALL SELECT 'TEC-007', 'Smartwatch deportivo', 389000, 'Tecnología'
    UNION ALL SELECT 'ROP-003', 'Chaqueta impermeable', 159900, 'Ropa'
    UNION ALL SELECT 'ROP-004', 'Tenis urbanos', 239900, 'Ropa'
    UNION ALL SELECT 'ROP-005', 'Camisa polo', 69900, 'Ropa'
    UNION ALL SELECT 'ROP-006', 'Medias deportivas x3', 24900, 'Ropa'
    UNION ALL SELECT 'HOG-002', 'Olla a presión', 189000, 'Hogar'
    UNION ALL SELECT 'HOG-003', 'Juego de toallas', 79900, 'Hogar'
    UNION ALL SELECT 'HOG-004', 'Lámpara LED de escritorio', 59900, 'Hogar'
    UNION ALL SELECT 'HOG-005', 'Licuadora', 249000, 'Hogar'
    UNION ALL SELECT 'MAQ-003', 'Pestañina a prueba de agua', 32000, 'Maquillaje'
    UNION ALL SELECT 'MAQ-004', 'Paleta de sombras', 58000, 'Maquillaje'
    UNION ALL SELECT 'MAQ-005', 'Protector solar FPS 50', 49900, 'Maquillaje'
    UNION ALL SELECT 'ALI-002', 'Arroz 5 kg', 24500, 'Alimentos'
    UNION ALL SELECT 'ALI-003', 'Aceite 3 L', 38900, 'Alimentos'
    UNION ALL SELECT 'ALI-004', 'Chocolate de mesa', 9800, 'Alimentos'
    UNION ALL SELECT 'ALI-005', 'Panela x 4', 12500, 'Alimentos'
) n
JOIN categoria c ON c.nombre = n.categoria;

INSERT IGNORE INTO inventario_bodega (bodega_id, producto_id, cantidad)
SELECT b.id, p.id, x.cantidad
FROM (
    SELECT 'Bodega Central Bogotá' AS bodega, 'TEC-003' AS sku, 300 AS cantidad
    UNION ALL SELECT 'Bodega Central Bogotá', 'TEC-004', 180
    UNION ALL SELECT 'Bodega Central Bogotá', 'TEC-005', 120
    UNION ALL SELECT 'Bodega Central Bogotá', 'TEC-006', 600
    UNION ALL SELECT 'Bodega Central Bogotá', 'TEC-007', 90
    UNION ALL SELECT 'Bodega Central Bogotá', 'HOG-002', 150
    UNION ALL SELECT 'Bodega Central Bogotá', 'HOG-004', 400
    UNION ALL SELECT 'Bodega Central Bogotá', 'ALI-002', 700
    UNION ALL SELECT 'Bodega Central Bogotá', 'ALI-003', 500
    UNION ALL SELECT 'Bodega Central Bogotá', 'MAQ-005', 6
    UNION ALL SELECT 'Bodega Central Bogotá', 'ROP-004', 84
    UNION ALL SELECT 'Bodega Medellín', 'ROP-003', 250
    UNION ALL SELECT 'Bodega Medellín', 'ROP-004', 300
    UNION ALL SELECT 'Bodega Medellín', 'ROP-005', 400
    UNION ALL SELECT 'Bodega Medellín', 'ROP-006', 500
    UNION ALL SELECT 'Bodega Medellín', 'TEC-006', 130
    UNION ALL SELECT 'Bodega Medellín', 'MAQ-004', 8
    UNION ALL SELECT 'Bodega Medellín', 'HOG-003', 2
    UNION ALL SELECT 'Bodega Cali', 'ALI-002', 800
    UNION ALL SELECT 'Bodega Cali', 'ALI-003', 450
    UNION ALL SELECT 'Bodega Cali', 'ALI-004', 600
    UNION ALL SELECT 'Bodega Cali', 'ALI-005', 300
    UNION ALL SELECT 'Bodega Cali', 'HOG-005', 70
    UNION ALL SELECT 'Bodega Cali', 'MAQ-003', 5
    UNION ALL SELECT 'Bodega Cali', 'TEC-007', 3
    UNION ALL SELECT 'Bodega Bucaramanga', 'ROP-005', 350
    UNION ALL SELECT 'Bodega Bucaramanga', 'ROP-006', 400
    UNION ALL SELECT 'Bodega Bucaramanga', 'MAQ-003', 220
    UNION ALL SELECT 'Bodega Bucaramanga', 'MAQ-004', 260
    UNION ALL SELECT 'Bodega Bucaramanga', 'MAQ-005', 180
    UNION ALL SELECT 'Bodega Bucaramanga', 'HOG-003', 120
    UNION ALL SELECT 'Bodega Bucaramanga', 'ALI-005', 40
    UNION ALL SELECT 'Bodega Bucaramanga', 'TEC-003', 7
    UNION ALL SELECT 'Bodega Barranquilla', 'ALI-004', 300
    UNION ALL SELECT 'Bodega Barranquilla', 'ALI-002', 250
    UNION ALL SELECT 'Bodega Barranquilla', 'HOG-002', 90
    UNION ALL SELECT 'Bodega Barranquilla', 'HOG-005', 60
    UNION ALL SELECT 'Bodega Barranquilla', 'ROP-003', 120
    UNION ALL SELECT 'Bodega Barranquilla', 'TEC-004', 4
    UNION ALL SELECT 'Bodega Barranquilla', 'HOG-004', 196
) x
JOIN bodega b ON b.nombre = x.bodega
JOIN producto p ON p.sku = x.sku;

SELECT b.nombre AS bodega, b.capacidad, COALESCE(SUM(i.cantidad), 0) AS unidades,
       ROUND(COALESCE(SUM(i.cantidad), 0) * 100 / b.capacidad, 1) AS ocupacion
FROM bodega b LEFT JOIN inventario_bodega i ON i.bodega_id = b.id
GROUP BY b.id, b.nombre, b.capacidad
ORDER BY b.id;

SELECT username, estado, bodega_id FROM usuario ORDER BY id;