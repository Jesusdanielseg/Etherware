# ADR-002: Motor de base de datos para Etherware

- **Estado:** Propuesto — pendiente de validación (recomendación: MariaDB 11.8)
- **Fecha:** 2026-12-18
- **Decisores:** Jesús Daniel Seguanes Arias
- **Fuentes:** `docs/04-architecture/diagrams/01-architecture-overview.md`, `docs/05-database/02-data-dictionary.csv`, `database/sql/script.sql`, `docs/05-database/diagrams/03-er-model.mwb`, ADR-001

## Contexto

La decisión sobre persistencia quedó aplazada hasta la fase de base de datos. Lo que ya se sabe:

- La documentación anterior proponía SQLite para desarrollo y PostgreSQL para producción.
- `database/sql/script.sql` y `docs/05-database/diagrams/03-er-model.mwb` fueron generados con MySQL Workbench y usan el esquema `mydb`.
- El entorno local tiene MariaDB 11.8.6 activo; no hay PostgreSQL ni `psql` instalados.
- El backend de ADR-001 exige acceso por JDBC en el backend base y por Spring Boot/JPA en el módulo con framework, lo que permite usar un motor relacional compatible con el driver JDBC.
- El diccionario actual usa tipos compatibles con MySQL/MariaDB (`VARCHAR`, `DECIMAL`, `DATETIME`, `TIMESTAMP`).

## Decisión

No se adopta todavía ningún motor de forma definitiva. La decisión se cerrará antes de escribir el DDL definitivo y de implementar los CRUD. La recomendación técnica es **MariaDB 11.8** por compatibilidad con MySQL, disponibilidad local y soporte JDBC.

## Criterios para la decisión

1. El motor debe ser relacional y tener driver JDBC disponible.
2. Debe permitir ejecutar el esquema corregido, semillas, restricciones y pruebas sin rehacer los artefactos existentes de base de datos.
3. Debe mantener compatibilidad con el driver configurado en el backend Java y en el módulo Spring Boot.
4. Las credenciales se manejarán por variables de entorno; no se versionarán secretos.
5. El esquema del proyecto no conservará el nombre `mydb`; se usará un nombre coherente con Etherware.
6. Cualquier cambio de motor implicará actualizar la documentación de arquitectura, despliegue, diccionario y diagramas.

## Alternativas evaluadas

1. **MariaDB 11.8 (recomendada):** ya está instalado y activo; es compatible con el script Workbench, con el driver de MySQL/MariaDB y con Spring Boot/MySQL.
2. **MySQL:** compatible con el script y los materiales de formación, pero no está instalado en el entorno local.
3. **SQLite:** simple para pruebas locales, pero no es el motor reflejado en el script ni en el `.mwb`.
4. **PostgreSQL:** figuraba en la arquitectura previa, pero no está instalado.

## Consecuencias

- No se escribirá DDL definitivo, `schema.sql`, `seeds` ni migraciones hasta cerrar este ADR y ADR-004.
- El backend Java, los CRUD y el módulo Spring Boot dependen de esta decisión y de la corrección del esquema.
- El aplazamiento no bloquea la actualización documental, pero sí la fase de base de datos y la implementación.

## Preguntas abiertas

- ¿Se adopta MariaDB 11.8 como motor oficial?
- ¿Se conserva `mydb` o se renombra el esquema a uno propio de Etherware?
- ¿Se mantiene una variante SQLite para pruebas o una única base MariaDB/MySQL?
