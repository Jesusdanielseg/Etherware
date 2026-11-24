# ADR-004: Reconciliación del esquema SQL, el diccionario y el ER

- **Estado:** Pendiente de ejecución (fase de base de datos)
- **Fecha:** 2026-12-18
- **Decisores:** Jesús Daniel Seguanes Arias
- **Fuentes:** `database/sql/script.sql`, `docs/05-database/02-data-dictionary.csv`, `docs/05-database/diagrams/01-er-model.md`, `docs/05-database/diagrams/03-er-model.mwb`, `docs/05-database/diagrams/04-model-er.png`

## Contexto

La base de datos se revisará después de la actualización documental. Se deja registrado el diagnóstico para no perderlo:

1. `usuarios` usa la columna `contraseña-hash`; el diccionario y el ER usan `contrasena_hash`.
2. `leads.id_usuario` tiene una FK hacia `usuarios(nombre)`, que no es la clave primaria.
3. `pedidos` tiene una FK compuesta inválida `(id_usuario, id_lead)` hacia `leads(id_leads, id_leads)` y otra FK vacía hacia `usuarios()`.
4. `detalle_pedidos.precio_unitario` es `DECIMAL` sin precisión ni escala.
5. Ninguna tabla tiene `AUTO_INCREMENT`; las PK se declaran `INT NOT NULL`.
6. Faltan valores por defecto para fechas, estados, `estado_entrega` y `stock_minimo`.
7. `productos.imagen_url` es `VARCHAR(45)` con índice único: una URL real no cabe y dos productos no pueden compartir imagen.
8. `productos.nombre` y `leads.telefono` son nullable aunque los requisitos los exigen; `usuarios.email` es nullable pese a ser credencial de acceso.
9. No existen tablas para roles/permisos, repartidores, entregas, pagos/comprobantes ni insumos; tampoco columnas para zona/origen del lead, categoría/unidad del producto, repartidor asignado, total del pedido o auditoría de creación/modificación.
10. El script usa el esquema `mydb` y `DEFAULT CHARACTER SET = binary` en `usuarios`; el proyecto no se llama `mydb`.
11. El modelo actual mezcla productos con insumos; el dominio define producto e insumo como conceptos distintos: producto es lo que se vende; insumo es lo que se usa para fabricar (por ejemplo, vasos y servilletas).
12. Las cantidades de inventario y de detalle de pedidos deben ser enteras.

El `.mwb` y `04-model-er.png` reproducen el mismo modelo defectuoso. El diccionario CSV es la fuente más cercana a la intención, pero también omite campos exigidos por las historias de usuario.

## Decisión

La corrección se ejecutará cuando se cierre ADR-002 (motor de base de datos). Criterios acordados:

- Corregir todas las FK, PK, tipos, nulabilidad, valores por defecto y restricciones antes de codificar cualquier CRUD.
- Usar un esquema con nombre de Etherware, no `mydb`.
- Separar **productos** (vendibles) e **insumos** (materias primas) en el modelo y en el diccionario.
- Mantener cantidades enteras en inventario y detalle de pedidos.
- Incluir roles y los cinco roles internos definidos en ADR-003, y modelar repartidor/entrega y validación de pago según los requisitos ya levantados.
- Versionar el DDL canónico y las semillas; conservar el script Workbench como legado o reemplazarlo según se decida en la fase.
- Actualizar diccionario, ER, `.mwb` y exportaciones para que los artefactos coincidan entre sí.
- No trasladar datos del esquema roto: la base de datos del proyecto se creará desde el DDL corregido.

## Consecuencias

- El script actual no debe ejecutarse como base definitiva.
- El backend Java, los CRUD y el módulo Spring Boot dependen de esta corrección.
- Hasta la fase de base de datos, los archivos actuales de `database/` y `docs/05-database/` se conservan como diagnóstico y no como esquema canónico.

## Preguntas abiertas (se resolverán en la fase de base de datos)

- ¿Qué motor se usará (ADR-002)?
- ¿Se renombra `script.sql` a `01_schema.sql` o se conserva como legado?
- ¿Qué tablas nuevas entran en el primer DDL: roles, repartidores, entregas, pagos, insumos?
- ¿Qué nombres de PK se usan: `id_usuario`, `id_producto`, etc., o se conservan los plurales del diccionario actual?
- ¿Cómo se modela la relación entre productos e insumos para la fabricación?
