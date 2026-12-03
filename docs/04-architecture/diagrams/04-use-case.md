# Casos de uso de Etherware

## 1. Alcance

Este documento organiza los casos de uso del sistema por módulo y los relaciona con requisitos e historias de usuario. La versión ampliada conserva los casos de uso originales del proyecto y agrega los flujos de inventario, pedidos, CRM, catálogo, usuarios y dashboard.

## 2. Actores

| Actor | Tipo | Descripción |
|---|---|---|
| Cliente | Externo | Consulta el catálogo, arma un carrito y envía un pedido por WhatsApp. |
| Vendedor | Interno | Registra pedidos, valida pagos y gestiona leads. |
| Encargado de Bodega | Interno | Registra movimientos, controla stock y genera reportes. |
| Coordinador Logístico | Interno | Asigna repartidores, planifica rutas y supervisa entregas. |
| Repartidor | Interno | Actualiza el estado de las entregas y registra novedades. |
| Administrador General | Interno | Administra usuarios, consulta el dashboard y supervisa la operación. |

## 3. Casos de uso por módulo

### M1 Inventario

| ID | Caso de uso | Actor principal | Requisitos | Historias |
|---|---|---|---|---|
| CU-INV-01 | Registrar movimiento de inventario | Encargado de Bodega | RF-001, RF-002 | US-INV-01 |
| CU-INV-02 | Consultar stock | Administrador General | RF-002 | US-INV-02 |
| CU-INV-03 | Revisar alertas de stock bajo | Encargado de Bodega | RF-003 | US-INV-03 |
| CU-INV-04 | Generar reporte de inventario | Administrador General | RF-004, RF-018 | US-INV-04 |

### M2 Pedidos y Entregas

| ID | Caso de uso | Actor principal | Requisitos | Historias |
|---|---|---|---|---|
| CU-ENT-01 | Registrar pedido | Vendedor / Coordinador Logístico | RF-005 | US-ENT-01 |
| CU-ENT-02 | Validar pago | Vendedor | RF-016 | US-ENT-02 |
| CU-ENT-03 | Asignar repartidor | Coordinador Logístico | RF-006 | US-ENT-03 |
| CU-ENT-04 | Planificar ruta | Coordinador Logístico | RF-007 | US-ENT-04 |
| CU-ENT-05 | Actualizar estado de entrega | Repartidor | RF-008 | US-ENT-05 |
| CU-ENT-06 | Confirmar entrega o registrar novedad | Repartidor | RF-009 | US-ENT-06 |

### M3 CRM/Leads

| ID | Caso de uso | Actor principal | Requisitos | Historias |
|---|---|---|---|---|
| CU-CRM-01 | Registrar lead | Vendedor / Administrador General | RF-010 | US-CRM-01 |
| CU-CRM-02 | Segmentar lead | Vendedor | RF-011 | US-CRM-02 |
| CU-CRM-03 | Contactar lead por WhatsApp | Vendedor | RF-012 | US-CRM-03 |

### Transversal Catálogo

| ID | Caso de uso | Actor principal | Requisitos | Historias |
|---|---|---|---|---|
| CU-CAT-01 | Consultar catálogo | Cliente | RF-013 | US-CAT-01 |
| CU-CAT-02 | Gestionar carrito | Cliente | RF-014 | US-CAT-02 |
| CU-CAT-03 | Realizar checkout por WhatsApp | Cliente | RF-015 | US-CAT-03 |

### Transversal Usuarios/Roles

| ID | Caso de uso | Actor principal | Requisitos | Historias |
|---|---|---|---|---|
| CU-USR-01 | Iniciar sesión | Usuario interno | RF-019, RNF-004 | US-USR-01 |
| CU-USR-02 | Administrar usuarios y roles | Administrador General | RF-019 | US-USR-02 |

### Transversal Dashboard

| ID | Caso de uso | Actor principal | Requisitos | Historias |
|---|---|---|---|---|
| CU-DASH-01 | Consultar dashboard | Administrador General | RF-017 | US-DASH-01 |

## 4. Casos de uso originales

Los archivos originales del proyecto se conservan en `use-cases/casos-uso-etherware-original.*` (YAML, DOT, PNG y SVG). La versión ampliada de este documento y el diagrama `04-use-case.mmd` / `04-use-case.png` son la referencia vigente.

## 5. Diagrama

- Fuente Mermaid: `04-use-case.mmd`.
- Imagen generada: `04-use-case.png`.
- Diagrama de contexto: `01-architecture-overview.md`.

## 6. Trazabilidad

La relación detallada entre requisitos, historias, casos de uso y pruebas se encuentra en `docs/02-requirements/03-traceability-matrix.md`.
