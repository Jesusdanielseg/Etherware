# ADR-005: Importación y ampliación de los casos de uso

- **Estado:** Aceptado
- **Fecha:** 2026-12-18
- **Decisores:** Jesús Daniel Seguanes Arias
- **Fuentes:** archivos base de casos de uso (YAML, DOT, PNG y SVG) fuera del repositorio; `docs/04-architecture/diagrams/`; `docs/02-requirements/requirements.csv`; `docs/02-requirements/user-stories/`; ADR-003

## Contexto

El repositorio no contiene casos de uso ni un diagrama de casos de uso. Los archivos fuente existen fuera del repositorio y declaran el sistema «Sistema Etherware» con tres actores y seis casos de uso:

| Actor | Casos de uso |
|---|---|
| Cliente | Consultar estado del pedido; Realizar pedido |
| Administrador | Asignar ruta de entrega; Gestionar inventario |
| Repartidor | Registrar novedad de entrega; Actualizar estado de entrega |

El diagrama original no incluye CRM/Leads, autenticación/RBAC, catálogo público ni la totalidad de los roles definidos en ADR-003.

## Decisión

Incluir en la documentación los casos de uso necesarios para cubrir los tres módulos y sus transversales. En la actualización documental se realizará:

1. Importar los archivos originales al repositorio en `docs/04-architecture/diagrams/use-cases/` (YAML, DOT, PNG y SVG) para conservar la fuente base.
2. Crear los artefactos de casos de uso:
   - `docs/04-architecture/diagrams/04-use-case.md`: actores, casos de uso, descripción breve y trazabilidad a RF/US.
   - `docs/04-architecture/diagrams/04-use-case.mmd`: fuente Mermaid equivalente.
   - `docs/04-architecture/diagrams/04-use-case.png`: exportación actualizada.
3. Ampliar el diagrama base para cubrir los casos necesarios, sin inventar requisitos: cada caso debe trazarse a un RF/US existente o a los procesos documentados.

### Cobertura mínima propuesta, trazada a requisitos existentes

| Actor | Casos de uso | Trazabilidad |
|---|---|---|
| Cliente | Consultar catálogo; Gestionar carrito; Realizar pedido por WhatsApp; Consultar estado del pedido | RF-013, RF-014, RF-015; caso base |
| Vendedor | Registrar pedido; Validar pago/comprobante; Gestionar leads; Contactar lead por WhatsApp | RF-005, RF-016, RF-010, RF-012 |
| Encargado de Bodega | Consultar stock; Registrar movimiento; Configurar alerta de stock mínimo; Generar reporte PDF | RF-001, RF-002, RF-003, RF-004, RF-018 |
| Coordinador Logístico | Asignar pedido a repartidor; Planificar/asignar ruta; Gestionar estado del pedido | RF-006, RF-007, RF-008 |
| Repartidor | Actualizar estado de entrega; Registrar novedad de entrega | RF-009; casos base |
| Administrador General | Gestionar usuarios y roles; Consultar dashboard; Supervisar módulos | RF-017, RF-019; transversales |

4. Enlazar el diagrama desde la documentación de arquitectura y desde la matriz de trazabilidad.

## Consecuencias

- El repositorio dejará de estar incompleto respecto a los casos de uso.
- Se conservarán los archivos originales como fuente base y una versión ampliada como versión del proyecto.
- La documentación de arquitectura y las pruebas podrán referenciar casos de uso concretos por actor y módulo.

## Preguntas abiertas

- Confirmar si el diagrama ampliado debe reemplazar al original en la presentación principal o mostrarse como versión 2 junto a la original.
