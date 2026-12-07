-- =====================================================================
--  LogiTrack S.A. - Sistema de gestion de bodegas
--  schema.sql: crea las tablas. Spring lo ejecuta solo al arrancar
--  (spring.sql.init.mode=always). Por eso todas usan IF NOT EXISTS.
--
--  Para ejecutarlo a mano en MySQL Workbench, primero:
--    CREATE DATABASE IF NOT EXISTS logitrack;
--    USE logitrack;
-- =====================================================================

-- Usuarios que inician sesion. La contraseña se guarda cifrada con BCrypt.
CREATE TABLE IF NOT EXISTS usuario (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50)  NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    rol      VARCHAR(20)  NOT NULL            -- ADMIN / EMPLEADO
);

CREATE TABLE IF NOT EXISTS bodega (
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre    VARCHAR(80)  NOT NULL,
    ubicacion VARCHAR(120) NOT NULL,
    capacidad INT          NOT NULL,          -- unidades maximas
    encargado VARCHAR(80)  NOT NULL
);

CREATE TABLE IF NOT EXISTS producto (
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre    VARCHAR(80)    NOT NULL,
    categoria VARCHAR(50)    NOT NULL,
    stock     INT            NOT NULL DEFAULT 0,   -- total en todas las bodegas
    precio    DECIMAL(12, 2) NOT NULL
);

-- Inventario por bodega: cuantas unidades de cada producto hay en cada bodega
CREATE TABLE IF NOT EXISTS bodega_producto (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    bodega_id   BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    cantidad    INT    NOT NULL DEFAULT 0,
    CONSTRAINT uk_bodega_producto UNIQUE (bodega_id, producto_id),
    CONSTRAINT fk_bp_bodega   FOREIGN KEY (bodega_id)   REFERENCES bodega (id),
    CONSTRAINT fk_bp_producto FOREIGN KEY (producto_id) REFERENCES producto (id)
);

-- Cabecera del movimiento (como venta)
CREATE TABLE IF NOT EXISTS movimiento (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    fecha             DATETIME    NOT NULL,
    tipo              VARCHAR(20) NOT NULL,   -- ENTRADA / SALIDA / TRANSFERENCIA
    usuario_id        BIGINT      NOT NULL,   -- empleado responsable
    bodega_origen_id  BIGINT      NULL,       -- NULL en ENTRADA
    bodega_destino_id BIGINT      NULL,       -- NULL en SALIDA
    CONSTRAINT fk_mov_usuario FOREIGN KEY (usuario_id)        REFERENCES usuario (id),
    CONSTRAINT fk_mov_origen  FOREIGN KEY (bodega_origen_id)  REFERENCES bodega (id),
    CONSTRAINT fk_mov_destino FOREIGN KEY (bodega_destino_id) REFERENCES bodega (id)
);

-- Productos y cantidades de cada movimiento (como detalle_venta)
CREATE TABLE IF NOT EXISTS detalle_movimiento (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    movimiento_id BIGINT NOT NULL,
    producto_id   BIGINT NOT NULL,
    cantidad      INT    NOT NULL,
    CONSTRAINT fk_det_movimiento FOREIGN KEY (movimiento_id) REFERENCES movimiento (id),
    CONSTRAINT fk_det_producto   FOREIGN KEY (producto_id)   REFERENCES producto (id)
);

-- Auditoria automatica (la llena el AuditoriaListener)
CREATE TABLE IF NOT EXISTS auditoria (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    operacion          VARCHAR(10) NOT NULL,  -- INSERT / UPDATE / DELETE
    fecha              DATETIME    NOT NULL,
    usuario            VARCHAR(50) NOT NULL,
    entidad            VARCHAR(50) NOT NULL,  -- Bodega / Producto / Movimiento
    entidad_id         BIGINT      NULL,
    valores_anteriores TEXT        NULL,      -- JSON
    valores_nuevos     TEXT        NULL       -- JSON
);
