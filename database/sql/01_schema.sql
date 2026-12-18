-- Esquema relacional de Etherware
-- Motor: MariaDB 11.8 (compatible con MySQL)
-- Uso: seleccionar la base de datos antes de ejecutar este archivo:
--   mysql -u root -p etherware < database/sql/01_schema.sql
--
-- Este script recrea las tablas del proyecto. No usar sobre una base con datos
-- que se quieran conservar.

SET NAMES utf8mb4;

DROP TABLE IF EXISTS entregas;
DROP TABLE IF EXISTS rutas;
DROP TABLE IF EXISTS pagos;
DROP TABLE IF EXISTS detalle_pedidos;
DROP TABLE IF EXISTS pedidos;
DROP TABLE IF EXISTS movimientos_inventario;
DROP TABLE IF EXISTS leads;
DROP TABLE IF EXISTS insumos;
DROP TABLE IF EXISTS productos;
DROP TABLE IF EXISTS clientes;
DROP TABLE IF EXISTS usuarios;
DROP TABLE IF EXISTS roles;

-- ---------------------------------------------------------------------------
-- Usuarios, roles y clientes
-- ---------------------------------------------------------------------------

CREATE TABLE roles (
    id_rol INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(50) NOT NULL,
    descripcion VARCHAR(150) NULL,
    PRIMARY KEY (id_rol),
    UNIQUE KEY uq_roles_nombre (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE usuarios (
    id_usuario INT NOT NULL AUTO_INCREMENT,
    id_rol INT NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL,
    contrasena_hash VARCHAR(255) NOT NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id_usuario),
    UNIQUE KEY uq_usuarios_email (email),
    KEY idx_usuarios_rol (id_rol),
    CONSTRAINT fk_usuarios_rol FOREIGN KEY (id_rol)
        REFERENCES roles (id_rol)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE clientes (
    id_cliente INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    direccion VARCHAR(255) NOT NULL,
    email VARCHAR(120) NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id_cliente),
    UNIQUE KEY uq_clientes_telefono (telefono)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------------
-- M1 Inventario: productos vendibles e insumos
-- ---------------------------------------------------------------------------

CREATE TABLE productos (
    id_producto INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    categoria VARCHAR(50) NOT NULL,
    unidad VARCHAR(20) NOT NULL DEFAULT 'Unidad',
    stock_actual INT NOT NULL DEFAULT 0,
    stock_minimo INT NOT NULL DEFAULT 5,
    precio DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    imagen_url VARCHAR(255) NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id_producto),
    UNIQUE KEY uq_productos_nombre (nombre),
    KEY idx_productos_categoria (categoria),
    CONSTRAINT chk_productos_stock CHECK (stock_actual >= 0),
    CONSTRAINT chk_productos_stock_minimo CHECK (stock_minimo >= 0),
    CONSTRAINT chk_productos_precio CHECK (precio >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE insumos (
    id_insumo INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    categoria VARCHAR(50) NOT NULL,
    unidad VARCHAR(20) NOT NULL DEFAULT 'Unidad',
    stock_actual INT NOT NULL DEFAULT 0,
    stock_minimo INT NOT NULL DEFAULT 5,
    costo_unitario DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id_insumo),
    UNIQUE KEY uq_insumos_nombre (nombre),
    KEY idx_insumos_categoria (categoria),
    CONSTRAINT chk_insumos_stock CHECK (stock_actual >= 0),
    CONSTRAINT chk_insumos_stock_minimo CHECK (stock_minimo >= 0),
    CONSTRAINT chk_insumos_costo CHECK (costo_unitario >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE movimientos_inventario (
    id_movimiento INT NOT NULL AUTO_INCREMENT,
    id_producto INT NULL,
    id_insumo INT NULL,
    id_usuario INT NOT NULL,
    tipo_movimiento VARCHAR(15) NOT NULL,
    cantidad INT NOT NULL,
    nota VARCHAR(255) NULL,
    fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_movimiento),
    KEY idx_movimientos_producto (id_producto),
    KEY idx_movimientos_insumo (id_insumo),
    KEY idx_movimientos_usuario (id_usuario),
    KEY idx_movimientos_fecha (fecha),
    CONSTRAINT fk_movimientos_producto FOREIGN KEY (id_producto)
        REFERENCES productos (id_producto),
    CONSTRAINT fk_movimientos_insumo FOREIGN KEY (id_insumo)
        REFERENCES insumos (id_insumo),
    CONSTRAINT fk_movimientos_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuarios (id_usuario),
    CONSTRAINT chk_movimientos_tipo CHECK (tipo_movimiento IN ('ENTRADA', 'SALIDA', 'DEVOLUCION')),
    CONSTRAINT chk_movimientos_cantidad CHECK (cantidad > 0),
    CONSTRAINT chk_movimientos_item CHECK (
        (id_producto IS NOT NULL AND id_insumo IS NULL)
        OR (id_producto IS NULL AND id_insumo IS NOT NULL)
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------------
-- M3 CRM/Leads
-- ---------------------------------------------------------------------------

CREATE TABLE leads (
    id_lead INT NOT NULL AUTO_INCREMENT,
    id_usuario INT NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    origen VARCHAR(30) NOT NULL,
    zona VARCHAR(10) NULL,
    temperatura VARCHAR(10) NULL,
    estado VARCHAR(15) NOT NULL DEFAULT 'NUEVO',
    ultimo_contacto DATETIME NULL,
    id_usuario_actualizacion INT NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id_lead),
    UNIQUE KEY uq_leads_telefono (telefono),
    KEY idx_leads_usuario (id_usuario),
    KEY idx_leads_estado (estado),
    KEY idx_leads_zona (zona),
    CONSTRAINT fk_leads_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuarios (id_usuario),
    CONSTRAINT fk_leads_usuario_actualizacion FOREIGN KEY (id_usuario_actualizacion)
        REFERENCES usuarios (id_usuario)
        ON DELETE SET NULL,
    CONSTRAINT chk_leads_zona CHECK (zona IS NULL OR zona IN ('NORTE', 'CENTRO', 'SUR')),
    CONSTRAINT chk_leads_temperatura CHECK (temperatura IS NULL OR temperatura IN ('FRIO', 'TIBIO', 'CALIENTE')),
    CONSTRAINT chk_leads_estado CHECK (estado IN ('NUEVO', 'CONTACTADO', 'CONVERTIDO', 'DESCARTADO'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------------
-- M2 Pedidos: pedidos, detalle, pagos, rutas y entregas
-- ---------------------------------------------------------------------------

CREATE TABLE pedidos (
    id_pedido INT NOT NULL AUTO_INCREMENT,
    id_cliente INT NOT NULL,
    id_lead INT NULL,
    id_usuario INT NOT NULL,
    estado_pago VARCHAR(15) NOT NULL DEFAULT 'PENDIENTE',
    estado_entrega VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    total DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    enlace_whatsapp VARCHAR(500) NULL,
    direccion_entrega VARCHAR(255) NOT NULL,
    id_usuario_actualizacion INT NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id_pedido),
    KEY idx_pedidos_cliente (id_cliente),
    KEY idx_pedidos_lead (id_lead),
    KEY idx_pedidos_usuario (id_usuario),
    KEY idx_pedidos_estado_pago (estado_pago),
    KEY idx_pedidos_estado_entrega (estado_entrega),
    KEY idx_pedidos_fecha (fecha_creacion),
    CONSTRAINT fk_pedidos_cliente FOREIGN KEY (id_cliente)
        REFERENCES clientes (id_cliente),
    CONSTRAINT fk_pedidos_lead FOREIGN KEY (id_lead)
        REFERENCES leads (id_lead)
        ON DELETE SET NULL,
    CONSTRAINT fk_pedidos_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuarios (id_usuario),
    CONSTRAINT fk_pedidos_usuario_actualizacion FOREIGN KEY (id_usuario_actualizacion)
        REFERENCES usuarios (id_usuario)
        ON DELETE SET NULL,
    CONSTRAINT chk_pedidos_estado_pago CHECK (estado_pago IN ('PENDIENTE', 'VALIDADO', 'RECHAZADO')),
    CONSTRAINT chk_pedidos_estado_entrega CHECK (estado_entrega IN (
        'PENDIENTE', 'EN_PREPARACION', 'ASIGNADA', 'EN_CAMINO',
        'ENTREGADO', 'FALLIDO', 'REPROGRAMADO', 'CANCELADO'
    )),
    CONSTRAINT chk_pedidos_total CHECK (total >= 0),
    CONSTRAINT chk_pedidos_rechazo CHECK (
        estado_pago <> 'RECHAZADO' OR estado_entrega = 'CANCELADO'
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE detalle_pedidos (
    id_detalle INT NOT NULL AUTO_INCREMENT,
    id_pedido INT NOT NULL,
    id_producto INT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(12,2) AS (cantidad * precio_unitario) STORED,
    PRIMARY KEY (id_detalle),
    UNIQUE KEY uq_detalle_pedido_producto (id_pedido, id_producto),
    KEY idx_detalle_producto (id_producto),
    CONSTRAINT fk_detalle_pedido FOREIGN KEY (id_pedido)
        REFERENCES pedidos (id_pedido)
        ON DELETE CASCADE,
    CONSTRAINT fk_detalle_producto FOREIGN KEY (id_producto)
        REFERENCES productos (id_producto),
    CONSTRAINT chk_detalle_cantidad CHECK (cantidad > 0),
    CONSTRAINT chk_detalle_precio CHECK (precio_unitario >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE pagos (
    id_pago INT NOT NULL AUTO_INCREMENT,
    id_pedido INT NOT NULL,
    monto DECIMAL(12,2) NOT NULL,
    metodo VARCHAR(30) NOT NULL,
    referencia_comprobante VARCHAR(100) NULL,
    estado VARCHAR(15) NOT NULL DEFAULT 'PENDIENTE',
    observacion VARCHAR(255) NULL,
    id_usuario_valida INT NULL,
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_validacion DATETIME NULL,
    PRIMARY KEY (id_pago),
    UNIQUE KEY uq_pagos_pedido (id_pedido),
    KEY idx_pagos_estado (estado),
    KEY idx_pagos_usuario_valida (id_usuario_valida),
    CONSTRAINT fk_pagos_pedido FOREIGN KEY (id_pedido)
        REFERENCES pedidos (id_pedido),
    CONSTRAINT fk_pagos_usuario_valida FOREIGN KEY (id_usuario_valida)
        REFERENCES usuarios (id_usuario),
    CONSTRAINT chk_pagos_monto CHECK (monto >= 0),
    CONSTRAINT chk_pagos_estado CHECK (estado IN ('PENDIENTE', 'VALIDADO', 'RECHAZADO')),
    CONSTRAINT chk_pagos_validacion CHECK (
        estado = 'PENDIENTE'
        OR (fecha_validacion IS NOT NULL AND id_usuario_valida IS NOT NULL)
    ),
    CONSTRAINT chk_pagos_rechazo CHECK (
        estado <> 'RECHAZADO'
        OR (observacion IS NOT NULL AND CHAR_LENGTH(TRIM(observacion)) > 0)
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE rutas (
    id_ruta INT NOT NULL AUTO_INCREMENT,
    id_usuario INT NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    fecha DATE NOT NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_ruta),
    KEY idx_rutas_usuario (id_usuario),
    KEY idx_rutas_fecha (fecha),
    CONSTRAINT fk_rutas_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuarios (id_usuario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE entregas (
    id_entrega INT NOT NULL AUTO_INCREMENT,
    id_pedido INT NOT NULL,
    id_repartidor INT NOT NULL,
    id_ruta INT NULL,
    orden_visita INT NULL,
    estado VARCHAR(15) NOT NULL DEFAULT 'ASIGNADA',
    fecha_asignacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_salida DATETIME NULL,
    fecha_confirmacion DATETIME NULL,
    nombre_recibe VARCHAR(100) NULL,
    nota_confirmacion VARCHAR(255) NULL,
    novedad VARCHAR(255) NULL,
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id_entrega),
    UNIQUE KEY uq_entregas_pedido (id_pedido),
    UNIQUE KEY uq_entregas_ruta_orden (id_ruta, orden_visita),
    KEY idx_entregas_repartidor (id_repartidor),
    KEY idx_entregas_estado (estado),
    CONSTRAINT fk_entregas_pedido FOREIGN KEY (id_pedido)
        REFERENCES pedidos (id_pedido),
    CONSTRAINT fk_entregas_repartidor FOREIGN KEY (id_repartidor)
        REFERENCES usuarios (id_usuario),
    CONSTRAINT fk_entregas_ruta FOREIGN KEY (id_ruta)
        REFERENCES rutas (id_ruta)
        ON DELETE SET NULL,
    CONSTRAINT chk_entregas_orden CHECK (orden_visita IS NULL OR orden_visita > 0),
    CONSTRAINT chk_entregas_estado CHECK (estado IN (
        'ASIGNADA', 'EN_CAMINO', 'ENTREGADO', 'FALLIDO', 'REPROGRAMADO'
    )),
    CONSTRAINT chk_entregas_confirmacion CHECK (
        estado <> 'ENTREGADO'
        OR (
            fecha_confirmacion IS NOT NULL
            AND nombre_recibe IS NOT NULL
            AND CHAR_LENGTH(TRIM(nombre_recibe)) > 0
        )
    ),
    CONSTRAINT chk_entregas_novedad CHECK (
        estado NOT IN ('FALLIDO', 'REPROGRAMADO')
        OR (novedad IS NOT NULL AND CHAR_LENGTH(TRIM(novedad)) > 0)
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
