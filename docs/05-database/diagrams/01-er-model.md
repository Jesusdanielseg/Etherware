# Modelo Entidad-Relación (ER)

**Descripción:** Estructura relacional de Etherware sobre **MariaDB 11.8**, base de datos `etherware`, motor InnoDB y codificación `utf8mb4`. El modelo separa los datos de usuarios y clientes, los productos vendibles de los insumos, y el ciclo de pedidos, pagos, rutas y entregas.

## 1. Criterios de diseño

- **Roles internos:** tabla `roles` con los cinco roles definidos en ADR-003. Los permisos se validan por rol en la aplicación; no hay tabla de permisos granular.
- **Clientes y usuarios:** `clientes` representa al comprador externo, que no se autentica. `usuarios` representa al personal interno y se relaciona con `roles`.
- **Repartidores:** un repartidor es un usuario con el rol *Repartidor*; por eso `entregas.id_repartidor` referencia `usuarios(id_usuario)` y no existe una tabla separada de repartidores.
- **Productos e insumos:** `productos` contiene artículos vendibles; `insumos` contiene materiales de elaboración o empaque. No se modela receta de fabricación porque no hay requisito que la exija.
- **Cantidades enteras:** el stock y las cantidades de movimientos y detalle se almacenan como `INT` y se validan con `CHECK`.
- **Estados:** se almacenan como códigos en mayúsculas y sin tildes, validados con `CHECK`; la interfaz puede mostrar su descripción en español.
- **Pago manual:** `pagos` registra el comprobante reportado y la decisión del Vendedor (validado o rechazado). `pedidos.estado_pago` conserva el estado consolidado para consultas.
- **Entregas:** `entregas` registra repartidor, ruta, orden de visita, estados y confirmación. `pedidos.estado_entrega` conserva el estado consolidado del pedido.
- **Auditoría:** los movimientos de inventario guardan `id_usuario`; pedidos y leads guardan usuario responsable, usuario de última actualización y marcas de tiempo.
- **Integridad:** las llaves foráneas, unicidad, nulabilidad y restricciones `CHECK` se aplican en la base de datos. Las columnas generadas y los valores por defecto reducen datos inconsistentes.
- **Persistencia:** el acceso será por JDBC y SQL explícito; el modelo no implica ORM.

## 2. Correspondencia con los módulos

| Ámbito | Tablas |
|---|---|
| Usuarios, roles y clientes | `roles`, `usuarios`, `clientes` |
| M1 Inventario | `productos`, `insumos`, `movimientos_inventario` |
| M3 CRM/Leads | `leads` |
| M2 Pedidos y Entregas | `pedidos`, `detalle_pedidos`, `pagos`, `rutas`, `entregas` |

## 3. Diagrama ER (Mermaid)

```mermaid
erDiagram
    ROLES {
        int id_rol PK
        varchar nombre UK
        varchar descripcion
    }

    USUARIOS {
        int id_usuario PK
        int id_rol FK
        varchar nombre
        varchar email UK
        varchar contrasena_hash
        tinyint activo
        datetime fecha_creacion
        datetime fecha_actualizacion
    }

    CLIENTES {
        int id_cliente PK
        varchar nombre
        varchar telefono UK
        varchar direccion
        varchar email
        datetime fecha_creacion
        datetime fecha_actualizacion
    }

    PRODUCTOS {
        int id_producto PK
        varchar nombre UK
        varchar categoria
        varchar unidad
        int stock_actual
        int stock_minimo
        decimal precio
        varchar imagen_url
        tinyint activo
        datetime fecha_creacion
        datetime fecha_actualizacion
    }

    INSUMOS {
        int id_insumo PK
        varchar nombre UK
        varchar categoria
        varchar unidad
        int stock_actual
        int stock_minimo
        decimal costo_unitario
        tinyint activo
        datetime fecha_creacion
        datetime fecha_actualizacion
    }

    MOVIMIENTOS_INVENTARIO {
        int id_movimiento PK
        int id_producto FK
        int id_insumo FK
        int id_usuario FK
        varchar tipo_movimiento
        int cantidad
        varchar nota
        datetime fecha
    }

    LEADS {
        int id_lead PK
        int id_usuario FK
        varchar nombre
        varchar telefono UK
        varchar origen
        varchar zona
        varchar temperatura
        varchar estado
        datetime ultimo_contacto
        int id_usuario_actualizacion FK
        datetime fecha_creacion
        datetime fecha_actualizacion
    }

    PEDIDOS {
        int id_pedido PK
        int id_cliente FK
        int id_lead FK
        int id_usuario FK
        varchar estado_pago
        varchar estado_entrega
        decimal total
        varchar enlace_whatsapp
        varchar direccion_entrega
        int id_usuario_actualizacion FK
        datetime fecha_creacion
        datetime fecha_actualizacion
    }

    DETALLE_PEDIDOS {
        int id_detalle PK
        int id_pedido FK
        int id_producto FK
        int cantidad
        decimal precio_unitario
        decimal subtotal
    }

    PAGOS {
        int id_pago PK
        int id_pedido FK
        decimal monto
        varchar metodo
        varchar referencia_comprobante
        varchar estado
        varchar observacion
        int id_usuario_valida FK
        datetime fecha_registro
        datetime fecha_validacion
    }

    RUTAS {
        int id_ruta PK
        int id_usuario FK
        varchar nombre
        date fecha
        datetime fecha_creacion
    }

    ENTREGAS {
        int id_entrega PK
        int id_pedido FK
        int id_repartidor FK
        int id_ruta FK
        int orden_visita
        varchar estado
        datetime fecha_asignacion
        datetime fecha_salida
        datetime fecha_confirmacion
        varchar nombre_recibe
        varchar nota_confirmacion
        varchar novedad
        datetime fecha_actualizacion
    }

    ROLES ||--o{ USUARIOS : asigna
    USUARIOS ||--o{ MOVIMIENTOS_INVENTARIO : registra
    USUARIOS ||--o{ LEADS : atiende
    USUARIOS |o--o{ LEADS : actualiza
    USUARIOS ||--o{ PEDIDOS : registra
    USUARIOS |o--o{ PEDIDOS : actualiza
    USUARIOS |o--o{ PAGOS : valida
    USUARIOS ||--o{ RUTAS : planifica
    USUARIOS ||--o{ ENTREGAS : reparte
    CLIENTES ||--o{ PEDIDOS : realiza
    LEADS |o--o{ PEDIDOS : origina
    PRODUCTOS ||--o{ DETALLE_PEDIDOS : incluido
    PEDIDOS ||--|{ DETALLE_PEDIDOS : contiene
    PEDIDOS ||--o| PAGOS : tiene
    PEDIDOS ||--o| ENTREGAS : genera
    RUTAS |o--o{ ENTREGAS : agrupa
    PRODUCTOS |o--o{ MOVIMIENTOS_INVENTARIO : afecta
    INSUMOS |o--o{ MOVIMIENTOS_INVENTARIO : afecta
```

> La imagen exportada está en `docs/05-database/diagrams/02-er-model.png`. El detalle exacto de tipos, longitudes, valores por defecto y restricciones está en `docs/05-database/02-data-dictionary.csv`.

## 4. Reglas de integridad y estados

### 4.1 Claves y unicidad

- Las llaves primarias usan la convención `id_<entidad_en_singular>` y son `INT AUTO_INCREMENT`, salvo `roles.id_rol`, que se siembra con los IDs 1 a 5.
- Son únicos: `roles.nombre`, `usuarios.email`, `clientes.telefono`, `productos.nombre`, `insumos.nombre` y `leads.telefono`.
- `detalle_pedidos` no repite producto dentro del mismo pedido: clave única `(id_pedido, id_producto)`.
- `pagos` y `entregas` tienen como máximo un registro por pedido: `id_pedido` es único en ambas tablas.
- `entregas` no repite el orden de visita dentro de una ruta: clave única `(id_ruta, orden_visita)`.

### 4.2 Relaciones y borrado

- Las llaves foráneas usan `RESTRICT` por defecto para proteger registros históricos.
- `detalle_pedidos.id_pedido` usa `ON DELETE CASCADE`: al eliminar un pedido de prueba se eliminan sus líneas.
- Son opcionales y usan `ON DELETE SET NULL` cuando corresponde: `leads.id_usuario_actualizacion`, `pedidos.id_lead`, `pedidos.id_usuario_actualizacion` y `entregas.id_ruta`.
- Las columnas de auditoría y referencias que participan en restricciones `CHECK` no usan acciones de borrado en cascada.

### 4.3 Restricciones `CHECK`

- `movimientos_inventario`: exige exactamente un ítem, es decir, `id_producto` o `id_insumo`, nunca ambos ni ninguno; `cantidad > 0`; tipo en `ENTRADA`, `SALIDA` o `DEVOLUCION`.
- `productos` e `insumos`: stock actual y mínimo no negativos; precio o costo no negativo.
- `leads`: `zona` en `NORTE`, `CENTRO`, `SUR` o `NULL`; `temperatura` en `FRIO`, `TIBIO`, `CALIENTE` o `NULL`; estado en `NUEVO`, `CONTACTADO`, `CONVERTIDO` o `DESCARTADO`.
- `pedidos`: `estado_pago` en `PENDIENTE`, `VALIDADO` o `RECHAZADO`; `estado_entrega` en `PENDIENTE`, `EN_PREPARACION`, `ASIGNADA`, `EN_CAMINO`, `ENTREGADO`, `FALLIDO`, `REPROGRAMADO` o `CANCELADO`; total no negativo; si el pago está `RECHAZADO`, la entrega debe estar `CANCELADO`.
- `detalle_pedidos`: cantidad entera mayor que cero y precio unitario no negativo. `subtotal` es una columna generada almacenada igual a `cantidad * precio_unitario`.
- `pagos`: monto no negativo; estado en `PENDIENTE`, `VALIDADO` o `RECHAZADO`; si el estado no es `PENDIENTE`, exige `fecha_validacion` e `id_usuario_valida`; un pago `RECHAZADO` exige observación no vacía.
- `entregas`: estado en `ASIGNADA`, `EN_CAMINO`, `ENTREGADO`, `FALLIDO` o `REPROGRAMADO`; `orden_visita` positivo o `NULL`; `ENTREGADO` exige fecha de confirmación y nombre de quien recibe; `FALLIDO` o `REPROGRAMADO` exigen novedad no vacía.

### 4.4 Reglas que coordina la aplicación

La base de datos protege la integridad estructural; el servicio Java debe coordinar en una misma transacción:

1. Insertar el movimiento de inventario y actualizar `stock_actual` de `productos` o `insumos`; si el stock queda negativo, se revierte la transacción.
2. Calcular `pedidos.total` a partir de `detalle_pedidos` y actualizar los estados consolidados `pedidos.estado_pago` y `pedidos.estado_entrega` junto con `pagos.estado` y `entregas.estado`.
3. Validar que el usuario asignado a `entregas.id_repartidor` tenga el rol *Repartidor* y que el usuario de `rutas.id_usuario` tenga el rol *Coordinador Logístico*.
4. Verificar al menos una línea de detalle antes de confirmar un pedido y aplicar las transiciones válidas de estado.

La base no usa triggers para estas reglas porque las operaciones se implementan en los servicios y DAO con JDBC y transacciones explícitas.

## 5. Scripts y artefactos

| Archivo | Uso |
|---|---|
| `database/sql/00_database.sql` | Crea la base `etherware` con `utf8mb4`. |
| `database/sql/01_schema.sql` | Crea las 12 tablas, llaves, índices y restricciones. Requiere seleccionar la base antes de ejecutarlo. |
| `database/seeds/01_seed.sql` | Inserta los cinco roles y un catálogo inicial de productos e insumos. No incluye usuarios ni contraseñas. |
| `docs/05-database/02-data-dictionary.csv` | Diccionario completo de columnas, tipos, llaves, nulabilidad, valores por defecto y descripción. |
| `docs/05-database/diagrams/02-er-model.png` | Exportación gráfica del modelo. |

El antiguo `database/sql/script.sql`, el archivo `03-er-model.mwb` y la imagen `04-model-er.png` se retiraron porque correspondían al esquema defectuoso generado con Workbench. El DDL canónico es `database/sql/01_schema.sql`.
