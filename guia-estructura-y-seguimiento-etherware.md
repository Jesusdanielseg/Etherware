# Guía de estructura y seguimiento de Etherware

## 1. Propósito

Esta guía describe la organización del repositorio, el stack vigente y la forma de trabajo del proyecto Etherware. Su objetivo es que cualquier persona pueda ubicar la documentación, el código y los artefactos de base de datos sin ambigüedad.

## 2. Descripción del proyecto

Etherware es una plataforma web para Fresitas que integra:

- Catálogo público con carrito y checkout por WhatsApp.
- M1 Inventario: productos, insumos, movimientos, stock, alertas y reportes.
- M2 Pedidos y Entregas: órdenes, validación manual de pagos, repartidores, rutas y estados.
- M3 CRM/Leads: prospectos, segmentación y contacto por WhatsApp.
- Usuarios y roles para el personal interno.
- Dashboard de indicadores.

Los roles internos son Administrador General, Encargado de Bodega, Coordinador Logístico, Vendedor y Repartidor. El Cliente es un actor externo del portal público.

## 3. Stack vigente

| Capa | Tecnología |
|---|---|
| Lenguaje | Java 17 LTS |
| Construcción | Maven |
| Persistencia | JDBC y SQL |
| Web | Jakarta Servlets, JSP, HTML5, CSS3 y JavaScript |
| Servidor | Apache Tomcat 10.1 |
| Base de datos | MariaDB 11.8 (ADR-002), base `etherware` |
| Control de versiones | Git y GitHub |
| IDE | Visual Studio Code con Extension Pack for Java |

El frontend existente se conserva como referencia visual y se integrará con la capa web Java.

## 4. Estructura del repositorio

```text
.
├── database/
│   ├── README.md            Instrucciones de aplicación del esquema
│   ├── sql/                 Scripts SQL del esquema y consultas
│   ├── migrations/          Cambios versionados del esquema
│   └── seeds/               Datos iniciales (roles y catálogo)
├── docs/
│   ├── 01-project/          Contexto, objetivos, stakeholders, roles y glosario
│   ├── 02-requirements/     Requisitos, historias y trazabilidad
│   ├── 03-processes/        Flujos de inventario, pedidos, leads y autenticación
│   ├── 04-architecture/     Arquitectura, clases, despliegue y casos de uso
│   ├── 05-database/         Diccionario, modelo entidad-relación y diagramas
│   ├── 06-ui-ux/            Navegación, sistema de diseño y wireframes
│   ├── 07-api/              Documentación de interfaces, si aplica
│   ├── 08-testing/          Planes y resultados de pruebas
│   ├── 09-deployment/       Despliegue y configuración
│   ├── 10-maintenance/      Mantenimiento y soporte
│   ├── 11-user-guides/      Guías de usuario
│   └── 12-decisions/        Decisiones de arquitectura (ADR)
├── src/
│   ├── frontend/            Prototipo HTML/CSS/JavaScript
│   ├── backend/             Código Java del servidor
│   └── mobile/              Reservado; no hay app nativa en el alcance
├── tests/                   Pruebas unitarias, de integración y funcionales
└── README.md                Presentación y guía rápida
```

## 5. Documentación

| Carpeta | Contenido |
|---|---|
| `01-project` | Contexto, problema, objetivos, stakeholders, equipo y glosario. |
| `02-requirements` | Requisitos funcionales y no funcionales, épicas, historias y matriz de trazabilidad. |
| `03-processes` | Flujos operativos y reglas de negocio. |
| `04-architecture` | Arquitectura general, diagrama de clases, despliegue y casos de uso. |
| `05-database` | Diccionario de datos, modelo entidad-relación y scripts de referencia. |
| `06-ui-ux` | Mapa de navegación, sistema de diseño y wireframes. |
| `07-api` | Documentación de endpoints o interfaces cuando existan. |
| `08-testing` | Estrategia, casos de prueba y resultados. |
| `09-deployment` | Requisitos de instalación, configuración y despliegue. |
| `10-maintenance` | Pautas de mantenimiento y evolución. |
| `11-user-guides` | Manuales de uso por rol. |
| `12-decisions` | ADR con decisiones y pendientes técnicos. |

## 6. Flujo de trabajo

1. **Documentar:** actualizar requisitos, procesos o diseño antes de implementar un cambio relevante.
2. **Diseñar:** revisar el impacto en base de datos, arquitectura e interfaz.
3. **Implementar:** construir una parte funcional completa y acotada.
4. **Validar:** ejecutar pruebas con datos válidos e inválidos.
5. **Registrar:** hacer un commit atómico y actualizar la documentación afectada.

### Convenciones de Git

- Mensajes descriptivos y en español.
- Un commit por unidad coherente de trabajo.
- No versionar credenciales, archivos compilados, dependencias locales ni paquetes generados.
- Revisar el estado con `git status` antes de cada commit.

## 7. Estado del proyecto

| Área | Estado |
|---|---|
| Documentación funcional | Unificada y actualizada |
| Prototipo frontend | Existente como referencia visual |
| Backend Java | Pendiente de implementación |
| Base de datos | Esquema definido y validado localmente (MariaDB 11.8) |
| Pruebas | Por implementar junto con cada módulo |
| Despliegue | Por definir en la fase técnica |

## 8. Criterios de calidad

- Requisitos e historias con criterios de aceptación verificables.
- Nombres y estructura consistentes en todo el proyecto.
- Validaciones en servidor y en base de datos.
- Mensajes de error claros para el usuario.
- Documentación y trazabilidad actualizadas.
- Commits pequeños, legibles y reversibles.
