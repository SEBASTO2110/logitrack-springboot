-- =====================================================================
--  data.sql: datos de prueba. Se ejecuta despues de schema.sql.
--  INSERT IGNORE: si el registro ya existe (mismo id) no lo vuelve a insertar,
--  asi la app se puede reiniciar sin duplicar datos.
--
--  Usuarios de prueba:
--    admin    / admin123     (ADMIN)
--    empleado / empleado123  (EMPLEADO)
-- =====================================================================

INSERT IGNORE INTO usuario (id, username, password, rol) VALUES
(1, 'admin',    '$2a$10$z7LZ7tECIxoTwdX50caqE.YckQR65qbsEvucb1ny80Rj4XUteNNse', 'ADMIN'),
(2, 'empleado', '$2a$10$kiRHNgo/tMUjOyh4DX7qT.HIHN.FSqsVHkBE30FcY4Vrl6vulEc86', 'EMPLEADO');

INSERT IGNORE INTO bodega (id, nombre, ubicacion, capacidad, encargado) VALUES
(1, 'Bodega Central Bogota',      'Bogota - Zona Industrial Montevideo', 5000, 'Carlos Ramirez'),
(2, 'Bodega Norte Medellin',      'Medellin - Itagui Cra 50 #12-30',     3000, 'Laura Gomez'),
(3, 'Bodega Costa Barranquilla',  'Barranquilla - Via 40 #75-20',        2000, 'Andres Perez');

-- stock = total en todas las bodegas (coincide con bodega_producto y con los movimientos de abajo)
INSERT IGNORE INTO producto (id, nombre, categoria, stock, precio) VALUES
(1, 'Portatil Lenovo ThinkPad', 'Tecnologia', 40,  3200000.00),
(2, 'Monitor Samsung 24',       'Tecnologia',  8,   650000.00),
(3, 'Silla ergonomica',         'Mobiliario',  7,   480000.00),
(4, 'Escritorio en L',          'Mobiliario', 12,   720000.00),
(5, 'Resma papel carta',        'Papeleria', 200,    18500.00),
(6, 'Toner HP 85A',             'Papeleria',   7,   210000.00),
(7, 'Impresora Epson L3250',    'Tecnologia',  8,   890000.00),
(8, 'Caja carton mediana',      'Empaque',   130,     3500.00);

-- Inventario actual de cada bodega
INSERT IGNORE INTO bodega_producto (id, bodega_id, producto_id, cantidad) VALUES
(1,  1, 1,  30), (2,  1, 2,   8), (3,  1, 3,   7), (4,  1, 5, 150),
(5,  2, 4,   6), (6,  2, 6,   2), (7,  2, 7,   8), (8,  2, 8,  30), (9, 2, 1, 5), (10, 2, 5, 50),
(11, 3, 6,   5), (12, 3, 8, 100), (13, 3, 1,   5), (14, 3, 4,   6);

-- Historial de movimientos (noviembre y diciembre de 2026)
INSERT IGNORE INTO movimiento (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id) VALUES
(1, '2026-11-03 08:30:00', 'ENTRADA',       1, NULL, 1),
(2, '2026-11-05 10:15:00', 'ENTRADA',       1, NULL, 2),
(3, '2026-11-12 14:00:00', 'TRANSFERENCIA', 2, 1,    2),
(4, '2026-11-20 09:45:00', 'SALIDA',        2, 1,    NULL),
(5, '2026-11-28 16:20:00', 'ENTRADA',       2, NULL, 3),
(6, '2026-12-02 11:10:00', 'SALIDA',        2, 2,    NULL),
(7, '2026-12-04 15:30:00', 'TRANSFERENCIA', 1, 2,    3);

INSERT IGNORE INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad) VALUES
(1,  1, 1,  40), (2,  1, 2,  30), (3,  1, 3,  25), (4,  1, 5, 200),
(5,  2, 4,  12), (6,  2, 6,  20), (7,  2, 7,   8), (8,  2, 8, 150),
(9,  3, 1,  10), (10, 3, 5,  50),
(11, 4, 2,  22), (12, 4, 3,  18),
(13, 5, 6,   5), (14, 5, 8, 100),
(15, 6, 8, 120), (16, 6, 6,  18),
(17, 7, 1,   5), (18, 7, 4,   6);

-- Algunas auditorias de ejemplo (las nuevas las crea el sistema solo)
INSERT IGNORE INTO auditoria (id, operacion, fecha, usuario, entidad, entidad_id, valores_anteriores, valores_nuevos) VALUES
(1, 'INSERT', '2026-11-01 08:00:00', 'admin', 'Bodega', 1, NULL,
 '{"id":1,"nombre":"Bodega Central Bogota","ubicacion":"Bogota - Zona Industrial Montevideo","capacidad":5000,"encargado":"Carlos Ramirez"}'),
(2, 'INSERT', '2026-11-01 08:05:00', 'admin', 'Producto', 2, NULL,
 '{"id":2,"nombre":"Monitor Samsung 24","categoria":"Tecnologia","stock":0,"precio":650000.00}'),
(3, 'UPDATE', '2026-11-15 12:00:00', 'admin', 'Producto', 2,
 '{"id":2,"nombre":"Monitor Samsung 24","categoria":"Tecnologia","stock":30,"precio":620000.00}',
 '{"id":2,"nombre":"Monitor Samsung 24","categoria":"Tecnologia","stock":30,"precio":650000.00}'),
(4, 'INSERT', '2026-11-20 09:45:00', 'empleado', 'Movimiento', 4, NULL,
 '{"id":4,"fecha":"2026-11-20T09:45","tipo":"SALIDA","usuario":"empleado","bodegaOrigenId":1,"bodegaDestinoId":null}');
