# ADR-003: Definición de los tres módulos canónicos de Etherware

- **Estado:** Aceptado
- **Fecha:** 2026-12-18
- **Decisores:** Jesús Daniel Seguanes Arias
- **Fuentes:** `docs/01-project/01-project_overview.md`, `docs/02-requirements/requirements.csv`, `docs/02-requirements/user-stories/`, `docs/04-architecture/diagrams/`, `docs/06-ui-ux/01-navigation-map.md`

## Contexto

Etherware se organiza en tres módulos principales y el prototipo front-end existente sirve como referencia visual. La visión general y `requirements.csv` contenían cinco y siete etiquetas de módulo respectivamente, lo que generaba ambigüedad.

## Decisión

Adoptar como **tres módulos canónicos de implementación**:

| Módulo | Alcance funcional | Requisitos | Historias |
|---|---|---|---|
| M1 Inventario | Registro de movimientos, stock, alertas, reportes PDF | RF-001, RF-002, RF-003, RF-004, RF-018 | US-INV-01 a US-INV-04 |
| M2 Pedidos y Entregas | Registro de pedidos, validación de pagos, asignación de rutas, estados y confirmación de entrega | RF-005, RF-006, RF-007, RF-008, RF-009, RF-016 | US-ENT-01, US-ENT-02 y las que se completen en la actualización documental |
| M3 CRM/Leads | Registro, segmentación y contacto inicial de leads | RF-010, RF-011, RF-012 | US-CRM-01 a US-CRM-03 |

Se consideran **transversales** a los tres módulos:

- Catálogo público y checkout por WhatsApp: RF-013, RF-014, RF-015.
- Analítica y dashboard: RF-017.
- Autenticación, usuarios y RBAC: RF-019 y US-USR-01 a US-USR-03.

## Roles y actores

Roles internos del sistema (portal privado):

1. Administrador General
2. Encargado de Bodega
3. Coordinador Logístico
4. Vendedor
5. Repartidor

Actor externo del portal público:

- Cliente (sin registro obligatorio; navega catálogo, arma carrito y realiza pedido por WhatsApp).

## Reglas de dominio

- **Producto e insumo son conceptos distintos:** producto es el artículo que se vende; insumo es la materia prima o material de fabricación (por ejemplo, vasos y servilletas del prototipo). El modelo de datos y la documentación deben representarlos por separado.
- Las cantidades de inventario y de pedidos son **números enteros**.
- El pago se valida manualmente en el flujo de WhatsApp/Pedidos; no hay pasarela de pago automática en el alcance actual.
- Los estados de pago, entrega y pedido se conservarán según los procesos documentados y se unificarán en la documentación funcional.
- El front-end será web responsive; no habrá aplicación móvil nativa en este alcance.

## Consecuencias

- `requirements.csv` y las historias se actualizarán para usar M1/M2/M3 y los transversales, sin inventar requisitos.
- La matriz de trazabilidad relacionará RF, historias, casos de uso, tablas y entregables.
- El diagrama de casos de uso se ampliará para cubrir los tres módulos y los roles (ADR-005).
- El modelo relacional deberá separar productos e insumos (ADR-004).
- La documentación se organizará sin carpeta de Scrum; el seguimiento se conserva en requisitos, procesos y decisiones.

## Preguntas abiertas

- Ninguna sobre el alcance de los tres módulos; el detalle de tablas y campos se definirá en la fase de base de datos.
