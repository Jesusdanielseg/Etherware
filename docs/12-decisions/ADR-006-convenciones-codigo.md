# ADR-006: Convenciones de código, estructura y dependencias

- **Estado:** Aceptado
- **Fecha:** 2026-12-18
- **Decisores:** Jesús Daniel Seguanes Arias
- **Fuentes:** ADR-001, ADR-004, estándares de codificación del proyecto

## Contexto

El proyecto necesita un código claro, mantenible y coherente entre módulos, implementado con Java 17, Maven y una base de datos relacional. Se busca un equilibrio entre simplicidad y robustez: funcionalidad completa, validaciones y persistencia real, sin sobreingeniería ni dependencias innecesarias.

El backend base utiliza JDBC, Servlets y JSP; el módulo con framework utiliza Spring Boot. Cada parte debe mantener un estilo común y límites claros entre capas.

## Decisión

### 1. Convenciones generales

- Nombres descriptivos y consistentes con el dominio en español: `camelCase` para variables y métodos, `PascalCase` para clases e interfaces, `UPPER_SNAKE_CASE` para constantes y paquetes en minúsculas.
- Indentación de 4 espacios, líneas de hasta 100 caracteres y llaves de apertura en la misma línea de la declaración.
- Javadoc en clases, interfaces, constructores y métodos públicos; comentarios breves para explicar decisiones o reglas de negocio, no código obvio.
- Métodos cortos, condiciones legibles y manejo explícito de errores. Sin código comentado, imports con comodín ni lógica de negocio en JSP.
- Evitar reflexión, proxies dinámicos, anotaciones personalizadas, genéricos avanzados, patrones innecesarios e interfaces o clases abstractas sin propósito.

### 2. Backend base con JDBC, Servlets y JSP

- Paquetes por módulo: `com.etherware.<modulo>.modelo`, `.dao`, `.web` y `.util` (o equivalente acordado).
- POJOs con atributos, constructor, getters/setters y validaciones básicas.
- DAO con `Connection`, `PreparedStatement`, `ResultSet` y `try-with-resources`; SQL en mayúsculas, marcadores `?` y transacciones básicas cuando se requiera.
- Servlets con `doGet`/`doPost`, validación en servidor, mensajes comprensibles y `forward`/redirect a JSP.
- JSP en `WEB-INF/views/` con JSTL/EL; formularios HTML con validaciones básicas de apoyo en JavaScript.
- No usar en este backend: Spring Boot, Hibernate/JPA, Lombok, MapStruct, Apache Commons, frameworks front-end, microservicios, DDD, arquitectura hexagonal, CQRS ni capas vacías.

### 3. Módulo con Spring Boot

- Un solo módulo acotado, separado del backend base.
- Dependencias mínimas: `spring-boot-starter-web`, `spring-boot-starter-data-jpa`, validación si el caso lo requiere y driver JDBC de MariaDB.
- Estructura sencilla: entidad(es), repositorio(s) de Spring Data, servicio solo si hay lógica real, controlador y vistas o respuestas JSON según el alcance.
- Uso de JPA/Hibernate permitido solo en este módulo, con entidades explícitas y consultas comprensibles.
- Configuración en `application.properties` con variables de entorno para credenciales; sin perfiles innecesarios.
- Evitar Spring Security, Spring Cloud, Spring Batch, WebFlux, mensajería, caché distribuida, Docker/Kubernetes y extras no exigidos.

### 4. Validaciones y manejo de errores

- Validar en servidor y en base de datos: campos obligatorios, longitudes máximas/mínimas, números enteros y rangos, fechas válidas, correos/teléfonos/URLs, caracteres especiales y cantidades enteras.
- Complementar con validaciones HTML/JS simples, sin confiar solo en el cliente.
- Mostrar mensajes claros al usuario y evitar exponer trazas, SQL sensible o credenciales.
- No concatenar datos del usuario en SQL; usar `PreparedStatement` o consultas parametrizadas.

### 5. Pruebas, Git y documentación

- Probar cada caso de uso y documentar los casos de validación con datos reproducibles.
- Usar JUnit cuando aplique; como mínimo, mantener pruebas manuales documentadas.
- Commits atómicos y descriptivos en español; excluir `target/`, binarios, `.env`, paquetes comprimidos y archivos temporales.
- README con objetivo, requisitos, ejecución y pruebas.

## Consecuencias

- El código tendrá una estructura directa y explicable, con menos capas que un proyecto empresarial pero con todas las funcionalidades y validaciones requeridas.
- El backend base y el módulo Spring Boot quedan separados tecnológicamente y comparten las convenciones de nombres y validación.
- Cualquier dependencia adicional deberá justificarse en un ADR o en el README del módulo.

## Preguntas abiertas

- Definir el módulo concreto que se implementará con Spring Boot y la versión estable compatible con Java 17 y el material de formación.
