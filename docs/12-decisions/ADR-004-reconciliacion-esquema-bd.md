# ADR-004: Reconciliación del esquema SQL, el diccionario y el ER

- **Estado:** Aceptado (ejecutado en la fase de base de datos)
- **Fecha:** 2026-12-18
- **Decisores:** Jesús Daniel Seguanes Arias
- **Fuentes:** `database/sql/00_database.sql`, `database/sql/01_schema.sql`, `database/seeds/01_seed.sql`, `docs/05-database/02-data-dictionary.csv`, `docs/05-database/diagrams/01-er-model.md`, `docs/05-database/diagrams/02-er-model.png`, `docs/04-architecture/diagrams/02-class-diagram.md`, ADR-002, ADR-003

## Contexto

Antes de la fase de base de datos, el esquema generado con MySQL Workbench y el diccionario no coincidían. El diagnóstico registrado fue:

1. `usuarios` usaba la columna `contraseña-hash`; el diccionario y el ER usaban `contrasena_hash`.
2. `leads.id_usuario` tenía una FK hacia `usuarios(nombre)`, que no es la clave primaria.
3. `pedidos` tenía una FK compuesta inválida `(id_usuario, id_lead)` hacia `leads(id_leads, id_leads)` y otra FK vacía hacia `usuarios()`.
4. `detalle_pedidos.precio_unitario` era `DECIMAL` sin precisión ni escala.
5. Ninguna tabla tenía `AUTO_INCREMENT`; las PK se declaraban `INT NOT NULL`.
6. Faltaban valores por defecto para fechas, estados, `estado_entrega` y `stock_minimo`.
7. `productos.imagen_url` era `VARCHAR(45)` con índice único: una URL real no cabe y dos productos no pueden compartir imagen.
8. `productos.nombre` y `leads.telefono` eran nullable aunque los requisitos los exigen; `usuarios.email` era nullable pese a ser credencial de acceso.
9. No existían tablas para roles/permisos, repartidores, entregas, pagos/comprobantes ni insumos; tampoco columnas para zona/origen del lead, categoría/unidad del producto, repartidor asignado, total del pedido o auditoría de creación/modificación.
10. El script usaba el esquema `mydb` y `DEFAULT CHARACTER SET = binary` en `usuarios`.
11. El modelo mezclaba productos con insumos; el dominio define producto e insumo como conceptos distintos.
12. Las cantidades de inventario y de detalle de pedidos debían ser enteras.

El `.mwb` y `04-model-er.png` reproducían el mismo modelo defectuoso. El diccionario CSV era la fuente más cercana a la intención, pero también omitía campos exigidos por las historias de usuario.

## Decisión

Se ejecutó la reconciliación completa sobre **MariaDB 11.8**, con base `etherware`, y se dejó un único conjunto de artefactos coherentes:

| Artefacto | Contenido canónico |
|---|---|
| `database/sql/00_database.sql` | Creación de la base `etherware` en `utf8mb4`. |
| `database/sql/01_schema.sql` | 12 tablas, PK, FK, índices, valores por defecto, columnas generadas y restricciones `CHECK`. |
| `database/seeds/01_seed.sql` | Cinco roles internos y catálogo inicial de productos e insumos. No contiene usuarios ni contraseñas. |
| `docs/05-database/02-data-dictionary.csv` | Diccionario completo de las 12 tablas y sus 105 columnas. |
| `docs/05-database/diagrams/01-er-model.md` | Modelo ER en Mermaid, reglas de integridad y transiciones coordinadas por la aplicación. |
| `docs/05-database/diagrams/02-er-model.png` | Exportación gráfica del ER corregido. |

El antiguo `database/sql/script.sql` fue reemplazado por `01_schema.sql` y retirado del repositorio, junto con `03-er-model.mwb` y `04-model-er.png`, porque no debían seguir usándose como fuente de verdad.

### Correcciones aplicadas

- Se corrigieron todas las PK a `id_<entidad_en_singular>` con `AUTO_INCREMENT` cuando corresponde; `roles.id_rol` usa IDs fijos de semilla 1 a 5.
- Se corrigieron las FK inválidas y se nombraron todas las restricciones (`fk_<tabla>_<columna>`, `chk_<tabla>_<regla>`, `uq_<tabla>_<columna>`).
- Se definieron tipos precisos (`DECIMAL(10,2)` y `DECIMAL(12,2)`), nulabilidad explícita, valores por defecto y columnas de auditoría con marcas de tiempo.
- Se eliminó la unicidad de `productos.imagen_url`; la columna ahora es `VARCHAR(255) NULL`.
- Se separaron `productos` e `insumos`, con stock, unidades, categorías y precios/costos propios.
- Se agregaron `roles`, `clientes`, `pagos`, `rutas` y `entregas`, además de ajustar `usuarios`, `leads`, `pedidos`, `detalle_pedidos` y `movimientos_inventario`.
- Se incorporó `direccion_entrega`, `enlace_whatsapp` de hasta 500 caracteres, `total` del pedido, zona/temperatura/origen del lead y campos de auditoría.
- Se aplicaron restricciones `CHECK` para cantidades enteras, stock/precio no negativos, coherencia producto/insumo en movimientos, estados válidos y campos obligatorios en pagos y entregas confirmadas.

### Decisiones de modelado

- **Repartidores:** no existe una tabla separada de repartidores. Un repartidor es un usuario con el rol *Repartidor*; `entregas.id_repartidor` referencia `usuarios(id_usuario)`.
- **Roles y permisos:** se versiona el catálogo de cinco roles internos en `roles`. No se crea una tabla granular de permisos; las reglas de acceso se validan por rol en la aplicación.
- **Productos e insumos:** se mantienen como tablas separadas. No se modela receta/BOM ni consumo automático de insumos porque no hay requisito que lo exija; los movimientos de inventario registran el ítem afectado.
- **Estados:** se almacenan como códigos en mayúsculas sin tildes (`PENDIENTE`, `EN_PREPARACION`, `ENTREGADO`, `DEVOLUCION`, etc.) validados con `CHECK`. La interfaz muestra su nombre en español.
- **Estados consolidados:** `pedidos.estado_pago` y `pedidos.estado_entrega` permiten consultar el pedido rápidamente; `pagos.estado` y `entregas.estado` conservan el detalle operativo. La aplicación debe actualizarlos en una misma transacción.
- **Auditoría:** los movimientos de inventario guardan `id_usuario`; leads y pedidos incluyen `id_usuario`, `id_usuario_actualizacion` y marcas de tiempo. Los catálogos y clientes conservan `fecha_creacion` y `fecha_actualizacion`.
- **Subtotal:** `detalle_pedidos.subtotal` es una columna generada almacenada (`cantidad * precio_unitario`), por lo que no puede quedar desincronizada.
- **Eliminación:** las FK usan `RESTRICT` por defecto para proteger el histórico. `detalle_pedidos.id_pedido` usa `ON DELETE CASCADE`; las referencias opcionales de auditoría, lead origen y ruta usan `ON DELETE SET NULL`.
- **Semillas:** solo incluyen roles y catálogo de ejemplo. No se versionan usuarios ni contraseñas de demostración; los usuarios internos se crearán desde la aplicación con hash seguro.

## Validación realizada

La validación se ejecutó localmente con MariaDB 11.8.6 sobre la base temporal `daniel`, ya que el usuario local no tiene privilegio para crear bases nuevas:

- Se cargaron `01_schema.sql` y `01_seed.sql`: 12 tablas, 5 roles, 3 productos y 4 insumos.
- Se comprobó la idempotencia de las semillas ejecutándolas dos veces.
- Se ejecutó un flujo completo: usuarios, movimientos de producto e insumo, cliente, lead, pedido con lead, dos líneas de detalle con subtotal generado, pago pendiente a validado, ruta y entrega hasta `ENTREGADO`.
- Se verificaron más de 25 casos negativos, entre ellos correos y teléfonos duplicados, tipos o estados inválidos, cantidades cero, movimientos con producto e insumo simultáneos, pagos inconsistentes, entregas sin confirmación o sin novedad y borrado de registros referenciados. Todos fueron rechazados por las restricciones.
- Las tablas de prueba se eliminan al finalizar la validación; el repositorio no conserva datos de prueba.

## Consecuencias

- El backend Java, los DAO y el módulo Spring Boot deben usar el esquema de `01_schema.sql` y el diccionario actualizado.
- El esquema no se migra desde `mydb`; no hay datos productivos que trasladar.
- `database/migrations/` queda reservado para cambios futuros del esquema; el DDL inicial es el punto de partida.
- Cualquier cambio posterior en tablas, columnas, estados o restricciones debe actualizar simultáneamente `01_schema.sql`, el diccionario CSV, el ER y los documentos de arquitectura afectados.
- La aplicación debe coordinar las reglas de negocio que la base no puede expresar por sí sola: actualización de stock, cálculo de totales, validación de roles y transiciones de estado.

## Preguntas resueltas

- **¿Qué motor se usa?** MariaDB 11.8, base `etherware` (ADR-002).
- **¿Se renombra `script.sql` a `01_schema.sql` o se conserva como legado?** Se reemplaza: `01_schema.sql` es canónico y `script.sql` se retiró.
- **¿Qué tablas nuevas entran en el primer DDL?** `roles`, `clientes`, `insumos`, `pagos`, `rutas` y `entregas`, además de las tablas de usuarios, inventario, leads y pedidos reconciliadas.
- **¿Qué nombres de PK se usan?** `id_usuario`, `id_producto`, `id_insumo`, `id_pedido`, `id_detalle`, `id_pago`, `id_ruta`, `id_entrega`, `id_lead`, `id_cliente`, `id_movimiento` e `id_rol`.
- **¿Cómo se modela la relación entre productos e insumos para la fabricación?** No se modela receta/BOM: productos e insumos son tablas independientes y los movimientos de inventario pueden afectar a uno u otro, nunca a ambos en el mismo registro.
