# Épica 01 — Gestión de inventario

## Descripción

Administrar los productos vendibles y los insumos de Fresitas, registrar sus movimientos y mantener actualizadas las existencias. El inventario debe distinguir entre **producto** (artículo que se vende) e **insumo** (material utilizado para elaborar o empacar), y manejar cantidades enteras.

**Módulo:** M1 Inventario

**Requisitos:** RF-001, RF-002, RF-003, RF-004, RF-018, RNF-010

---

## US-INV-01 — Registrar movimiento de inventario

**Como** Encargado de Bodega

**Quiero** registrar una entrada, salida o devolución de un producto o insumo

**Para** mantener actualizadas las existencias y conocer quién realizó el movimiento.

**Criterios de aceptación:**

- El usuario selecciona un producto o insumo existente.
- El tipo de movimiento puede ser Entrada, Salida o Devolución.
- La cantidad debe ser un número entero mayor que cero.
- La fecha, la hora y el usuario responsable se registran automáticamente.
- El sistema actualiza el stock de forma inmediata.
- El movimiento puede incluir una nota opcional.
- Si la operación falla, no se modifica el stock.

**Trazabilidad:** RF-001, RF-002, US-INV-01.

---

## US-INV-02 — Consultar stock en tiempo real

**Como** Administrador General

**Quiero** consultar las existencias actuales de productos e insumos

**Para** conocer la disponibilidad y tomar decisiones de reposición.

**Criterios de aceptación:**

- La tabla muestra nombre, categoría, unidad, stock actual y stock mínimo.
- Se puede buscar por nombre y filtrar por categoría.
- El stock se actualiza después de cada movimiento o venta.
- Los productos y los insumos se identifican con un tipo visible.
- La consulta no permite modificar datos.

**Trazabilidad:** RF-002, US-INV-02.

---

## US-INV-03 — Revisar alertas de stock bajo

**Como** Encargado de Bodega

**Quiero** visualizar los productos e insumos que están por agotarse

**Para** programar su reposición a tiempo.

**Criterios de aceptación:**

- Cada producto o insumo tiene un stock mínimo configurable.
- El sistema resalta los registros cuyo stock sea menor o igual al mínimo.
- Existe un filtro para ver solo los registros en alerta.
- La alerta se muestra en el panel de inventario y en el dashboard.
- La alerta no envía correos ni mensajes automáticos.

**Trazabilidad:** RF-003, US-INV-03.

---

## US-INV-04 — Generar reporte de inventario

**Como** Administrador General

**Quiero** exportar un reporte de inventario y costos

**Para** revisar la situación del almacén y compartirla con contabilidad.

**Criterios de aceptación:**

- Se puede filtrar por rango de fechas y categoría.
- El reporte incluye producto o insumo, categoría, stock actual, stock mínimo y costo unitario.
- El PDF muestra la fecha y hora de generación.
- La exportación puede realizarse en PDF y, cuando se requiera, en Excel.
- El reporte conserva los datos del momento de la consulta.

**Trazabilidad:** RF-004, RF-018, RNF-010, US-INV-04.
