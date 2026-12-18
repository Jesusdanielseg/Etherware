# ADR-002: Motor de base de datos para Etherware

- **Estado:** Aceptado
- **Fecha:** 2026-12-18
- **Decisores:** Jesús Daniel Seguanes Arias
- **Fuentes:** `docs/04-architecture/diagrams/01-architecture-overview.md`, `database/sql/00_database.sql`, `database/sql/01_schema.sql`, `database/seeds/01_seed.sql`, `docs/05-database/02-data-dictionary.csv`, `docs/05-database/diagrams/01-er-model.md`, ADR-001, ADR-004

## Contexto

La documentación inicial proponía SQLite para desarrollo y PostgreSQL para producción. Los artefactos previos de base de datos se habían generado con MySQL Workbench usando el esquema `mydb`, mientras que el entorno local dispone de MariaDB 11.8.6 activo y no tiene PostgreSQL ni `psql` instalados.

El backend definido en ADR-001 utiliza JDBC plano y un módulo aislado con Spring Boot/JPA, por lo que necesita un motor relacional con driver JDBC compatible. Además, la base de datos debe soportar el esquema reconciliado de ADR-004: restricciones `CHECK`, llaves foráneas, columnas generadas y transacciones.

## Decisión

Se adopta **MariaDB 11.8** como motor relacional oficial de Etherware para desarrollo y producción.

- La base de datos se denomina `etherware` (no se conserva `mydb`).
- El motor de almacenamiento es InnoDB y la codificación es `utf8mb4` con colación `utf8mb4_unicode_ci`.
- No se mantiene una variante SQLite ni PostgreSQL; las pruebas y la aplicación usan el mismo esquema MariaDB.
- El DDL canónico se versiona en `database/sql/01_schema.sql`, la creación de la base en `database/sql/00_database.sql` y los datos iniciales en `database/seeds/01_seed.sql`.
- Las credenciales de conexión se manejan por variables de entorno o configuración externa; no se escriben en el repositorio.
- El driver JDBC compatible con MariaDB/MySQL se definirá en las dependencias Maven cuando inicie la implementación, sin cambiar de motor.

## Criterios de decisión

1. El motor debe ser relacional y disponer de driver JDBC para Java 17.
2. Debe permitir ejecutar el esquema corregido, las semillas, las restricciones y las pruebas de integridad sin adaptar el modelo a otro dialecto.
3. Debe ser compatible con el backend JDBC/Servlet/JSP y con el módulo Spring Boot/JPA.
4. Debe estar disponible en el entorno local para validar antes de escribir el código.
5. Las credenciales deben permanecer fuera del control de versiones.

## Alternativas evaluadas

| Alternativa | Motivo de descarte |
|---|---|
| **MariaDB 11.8** | **Elegida:** está instalada y activa localmente, es compatible con SQL/JDBC y soporta las restricciones usadas. |
| MySQL | Compatible, pero no está instalado en el entorno local y no aporta ventaja sobre MariaDB para el alcance. |
| SQLite | Sencillo para pruebas, pero implica otro dialecto, otro driver y una validación distinta a la del motor oficial. |
| PostgreSQL | Figuraba en la arquitectura previa, pero no está instalado y habría requerido reescribir y validar otro DDL. |

## Consecuencias

- La base `etherware` se crea desde el DDL canónico; no se trasladan datos del esquema antiguo.
- El backend Java y el módulo Spring Boot usarán el mismo motor y el mismo esquema relacional.
- El diccionario de datos, el ER, la arquitectura y el despliegue reflejan MariaDB 11.8.
- La validación local se realizó con MariaDB 11.8.6: se cargaron las 12 tablas y las semillas, se ejecutó un flujo completo de pedido y se rechazaron más de 25 casos inválidos de llaves, tipos y restricciones `CHECK`.
- El usuario administrador de MariaDB debe crear la base y otorgar privilegios al usuario de la aplicación; el usuario local `daniel` solo tiene permisos sobre su propia base y por eso la validación se ejecutó allí de forma temporal.

## Preguntas resueltas

- **¿Se adopta MariaDB 11.8 como motor oficial?** Sí.
- **¿Se conserva `mydb` o se renombra el esquema?** Se usa `etherware`.
- **¿Se mantiene una variante SQLite para pruebas o una única base MariaDB?** Una única base MariaDB, sin variante SQLite.
