-- Datos iniciales de Etherware
-- Uso: seleccionar la base de datos con el esquema aplicado:
--   mysql -u root -p etherware < database/seeds/01_seed.sql
--
-- No se incluyen usuarios ni contraseñas de demostración en esta semilla.
-- Los usuarios internos se crearán desde la aplicación con su contraseña
-- almacenada como hash seguro.

INSERT INTO roles (id_rol, nombre, descripcion) VALUES
    (1, 'Administrador General', 'Supervisa la operación, administra usuarios y consulta el dashboard'),
    (2, 'Encargado de Bodega', 'Registra movimientos de inventario, controla existencias y revisa alertas'),
    (3, 'Coordinador Logístico', 'Asigna repartidores, planifica rutas y supervisa entregas'),
    (4, 'Vendedor', 'Registra pedidos, valida pagos y gestiona clientes potenciales'),
    (5, 'Repartidor', 'Consulta sus entregas, actualiza estados y registra novedades')
ON DUPLICATE KEY UPDATE
    nombre = VALUES(nombre),
    descripcion = VALUES(descripcion);

INSERT INTO productos
    (nombre, categoria, unidad, stock_actual, stock_minimo, precio, imagen_url, activo)
VALUES
    ('Fresas con crema', 'Postres', 'Unidad', 20, 5, 12000.00, NULL, 1),
    ('Cheesecake de fresas', 'Postres', 'Porción', 12, 4, 9500.00, NULL, 1),
    ('Cupcakes de fresa', 'Repostería', 'Unidad', 24, 6, 4500.00, NULL, 1)
ON DUPLICATE KEY UPDATE
    categoria = VALUES(categoria),
    unidad = VALUES(unidad),
    stock_minimo = VALUES(stock_minimo),
    precio = VALUES(precio),
    activo = VALUES(activo);

INSERT INTO insumos
    (nombre, categoria, unidad, stock_actual, stock_minimo, costo_unitario, activo)
VALUES
    ('Fresas', 'Frutas', 'Kilogramo', 15, 5, 8000.00, 1),
    ('Crema', 'Lácteos', 'Litro', 10, 3, 6000.00, 1),
    ('Vasos', 'Empaques', 'Unidad', 100, 20, 400.00, 1),
    ('Servilletas', 'Empaques', 'Unidad', 200, 40, 100.00, 1)
ON DUPLICATE KEY UPDATE
    categoria = VALUES(categoria),
    unidad = VALUES(unidad),
    stock_minimo = VALUES(stock_minimo),
    costo_unitario = VALUES(costo_unitario),
    activo = VALUES(activo);
