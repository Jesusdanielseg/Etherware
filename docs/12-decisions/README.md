# Decisiones de arquitectura (ADR)

Registro de las decisiones técnicas de Etherware. Cada documento describe el contexto, la decisión y sus consecuencias. Las decisiones en estado **Aceptado** rigen el desarrollo; las marcadas como **Propuesto** o **Pendiente** se validan antes de implementarse.

| ADR | Tema | Estado |
|---|---|---|
| [ADR-001](ADR-001-stack-java.md) | Stack Java del backend, JDBC/Servlets/JSP y módulo con Spring Boot | Aceptado |
| [ADR-002](ADR-002-motor-base-datos.md) | Motor de base de datos para el proyecto | Aceptado (MariaDB 11.8) |
| [ADR-003](ADR-003-definicion-tres-modulos.md) | Tres módulos canónicos, roles y reglas de dominio | Aceptado |
| [ADR-004](ADR-004-reconciliacion-esquema-bd.md) | Reconciliación del esquema SQL, el diccionario y el ER | Aceptado (ejecutado) |
| [ADR-005](ADR-005-casos-de-uso.md) | Definición y ampliación de los casos de uso | Aceptado |
| [ADR-006](ADR-006-convenciones-codigo.md) | Convenciones de código, estructura y dependencias | Aceptado |

## Alcance

Estas decisiones aplican al backend Java de Etherware, la base de datos relacional, la interfaz web responsive y la documentación técnica del proyecto. El motor y el esquema de base de datos quedaron definidos y validados en ADR-002 y ADR-004; las decisiones pendientes se limitan a la implementación del backend y del módulo Spring Boot.
