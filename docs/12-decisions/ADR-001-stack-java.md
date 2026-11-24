# ADR-001: Stack Java para el backend de Etherware

- **Estado:** Aceptado
- **Fecha:** 2026-12-18
- **Decisores:** Jesús Daniel Seguanes Arias
- **Fuentes:** `docs/04-architecture/diagrams/01-architecture-overview.md`, `docs/02-requirements/`, prototipo front-end existente, estándares de codificación del proyecto

## Contexto

La documentación y el prototipo front-end existentes se plantearon inicialmente con Python/FastAPI y el estándar PEP 8. Sin embargo, el proyecto requiere un backend Java con conexión a base de datos por JDBC, una capa web con Servlets y JSP, y un módulo que aplique un framework de Java. Además, el front-end debe ser web responsive y el control de versiones se gestiona con Git y GitHub.

## Decisión

Adoptar como stack oficial de Etherware:

| Capa | Tecnología |
|---|---|
| Lenguaje backend | Java 17 LTS (JDK 17) |
| Construcción y dependencias | Apache Maven |
| Acceso a datos del backend base | JDBC plano (`Connection`, `PreparedStatement`, `ResultSet`, transacciones; sin ORM) |
| Capa web del backend base | Jakarta Servlets, JSP/JSTL, HTML5, CSS3 y JavaScript Vanilla |
| Contenedor del backend base | Apache Tomcat 10.1 |
| Módulo con framework | Spring Boot mínimo con Java 17 y Maven; dependencias Web, Spring Data JPA/Hibernate, validación y driver MySQL/MariaDB |
| Base de datos | Pendiente de decisión en ADR-002; compatibilidad prevista con MySQL/MariaDB |
| Front-end | Prototipo HTML/CSS/JS existente como base visual; sin aplicación React nativa en el alcance actual |
| Control de versiones | Git y GitHub |
| Entorno de desarrollo | Visual Studio Code con Extension Pack for Java |

Reglas derivadas:

1. Retirar de la documentación activa y del código toda referencia a Python, FastAPI, Flask, SQLAlchemy, SQLModel y ORM heredado. El backend base se documentará y construirá en Java/JDBC/Servlets/JSP.
2. El prototipo front-end HTML/CSS/JavaScript existente se conserva como base visual y se conectará al backend Java.
3. Las credenciales de base de datos no se escriben en código; se manejan por variables de entorno o configuración externa.
4. El backend base no usa ORM ni Spring Boot; el módulo con Spring Boot es independiente y se implementa únicamente para aplicar el framework requerido, sin reescribir el CRUD JDBC/Servlet.
5. En el módulo Spring Boot se usará una configuración mínima y legible: un módulo acotado, entidades JPA, repositorio, servicio/controlador simples, validaciones y comentarios. Se evitarán módulos de seguridad, nube, mensajería o microservicios.
6. La base de datos y el esquema definitivo se resolverán en ADR-002 y ADR-004 antes de implementar los CRUD.

## Consecuencias

- La documentación de arquitectura, procesos, requisitos, diccionario y guías deberá actualizarse para eliminar el stack Python/FastAPI y reflejar Java/JDBC/Servlets/JSP, con la excepción acotada del módulo Spring Boot.
- Se verificarán e instalarán JDK 17, Maven y Tomcat 10.1 cuando inicie la implementación; el entorno local dispone de MariaDB 11.8 activo.
- Los módulos Java se ubicarán bajo la estructura Maven acordada; el front-end continuará en su carpeta existente.
- Si el entorno exige Tomcat 9 con `javax.servlet` en lugar de Tomcat 10.1 con `jakarta.servlet`, se ajustará la versión antes de codificar y se registrará en este ADR.
- Las decisiones sobre servicios web, API y componentes front-end adicionales se documentarán cuando entren en el alcance del proyecto.

## Preguntas abiertas

- Confirmar el motor de base de datos en ADR-002 (recomendación: MariaDB 11.8 compatible con MySQL).
- Definir el módulo concreto que se implementará con Spring Boot y la versión exacta de Spring Boot compatible con Java 17 (se fijará en el `pom.xml`).
