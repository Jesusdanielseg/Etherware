# ADR-005: Definición y ampliación de los casos de uso

- **Estado:** Aceptado
- **Fecha:** 2026-12-18
- **Decisores:** Jesús Daniel Seguanes Arias
- **Fuentes:** `docs/04-architecture/diagrams/`; `docs/02-requirements/requirements.csv`; `docs/02-requirements/user-stories/`; ADR-003

## Contexto

La referencia inicial de casos de uso de Etherware era breve: describía tres actores (Cliente, Administrador y Repartidor) y seis casos de uso. No incluía CRM/Leads, autenticación/RBAC, catálogo público ni la totalidad de los roles definidos en ADR-003.

Esa cobertura resultaba insuficiente para guiar el diseño de la interfaz, el modelado de datos y las pruebas de los tres módulos y sus componentes transversales.

## Decisión

Documentar en el repositorio una versión vigente, detallada y trazable de los casos de uso:

1. Mantener `docs/04-architecture/diagrams/04-use-case.md` con actores, catálogo de casos de uso, especificaciones, reglas, flujos y trazabilidad.
2. Usar `04-use-case.mmd` como fuente editable del diagrama en Mermaid.
3. Publicar las vistas del diagrama en `04-use-case.png` y `04-use-case.svg`.
4. Cubrir cada caso de uso con requisitos e historias existentes, sin inventar alcance:
   - Catálogo: CU-CAT-01 a CU-CAT-03.
   - Inventario: CU-INV-01 a CU-INV-03.
   - Pedidos y entregas: CU-PED-01, CU-PED-02, CU-LOG-01, CU-REP-01 y CU-REP-02.
   - CRM/Leads: CU-CRM-01 y CU-CRM-02.
   - Usuarios y dashboard: CU-USR-01, CU-USR-02 y CU-DASH-01.
5. Enlazar los casos de uso desde la documentación de arquitectura, los procesos y la matriz de trazabilidad.

La versión vigente reemplaza a la referencia inicial. No se mantienen copias duplicadas de diagramas antiguos en el repositorio; las fuentes editables y las vistas actuales son las que se conservan.

### Cobertura por ámbito

| Ámbito | Casos de uso | Requisitos |
|---|---|---|
| Catálogo | CU-CAT-01 a CU-CAT-03 | RF-005, RF-013, RF-014, RF-015 |
| Inventario | CU-INV-01 a CU-INV-03 | RF-001, RF-002, RF-003, RF-004, RF-018 |
| Pedidos y entregas | CU-PED-01, CU-PED-02, CU-LOG-01, CU-REP-01, CU-REP-02 | RF-005, RF-006, RF-007, RF-008, RF-009, RF-016 |
| CRM/Leads | CU-CRM-01, CU-CRM-02 | RF-010, RF-011, RF-012 |
| Usuarios y dashboard | CU-USR-01, CU-USR-02, CU-DASH-01 | RF-017, RF-019, RNF-004 |

## Consecuencias

- El repositorio cuenta con una especificación completa y vigente de los casos de uso.
- Los requisitos, historias y casos de uso quedan relacionados mediante la matriz de trazabilidad.
- Las decisiones de interfaz, datos y pruebas pueden referenciar casos de uso concretos por actor y módulo.
- La documentación evita duplicar artefactos y mantiene una sola versión editable del diagrama.

## Preguntas abiertas

Ninguna.
