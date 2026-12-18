# Base de datos de Etherware

Etherware usa **MariaDB 11.8** con el esquema relacional `etherware`, motor InnoDB y codificación `utf8mb4` (`utf8mb4_unicode_ci`). La definición completa, las reglas de integridad y el diccionario de datos están en `docs/05-database/`.

## Archivos

| Archivo | Contenido |
|---|---|
| `database/sql/00_database.sql` | Crea la base `etherware` con `utf8mb4`. Requiere privilegios de administrador. |
| `database/sql/01_schema.sql` | Crea las 12 tablas, llaves primarias y foráneas, índices, valores por defecto y restricciones `CHECK`. Debe ejecutarse seleccionando previamente la base. |
| `database/seeds/01_seed.sql` | Inserta los cinco roles internos y un catálogo inicial de productos e insumos. Es idempotente y no incluye usuarios ni contraseñas de demostración. |
| `database/migrations/` | Reservado para cambios incrementales posteriores del esquema. |
| `database/README.md` | Este documento. |

## Aplicación desde cero

Con un usuario administrador de MariaDB (por ejemplo `root`):

```bash
mariadb -u root -p < database/sql/00_database.sql
mariadb -u root -p etherware < database/sql/01_schema.sql
mariadb -u root -p etherware < database/seeds/01_seed.sql
```

En Windows con MySQL/MariaDB Client puede usarse el equivalente `mysql`:

```bash
mysql -u root -p < database/sql/00_database.sql
mysql -u root -p etherware < database/sql/01_schema.sql
mysql -u root -p etherware < database/seeds/01_seed.sql
```

Si la base `etherware` ya existe y el usuario de trabajo solo tiene permisos sobre ella, basta con aplicar el esquema y la semilla sobre esa base:

```bash
mariadb -u daniel -p etherware < database/sql/01_schema.sql
mariadb -u daniel -p etherware < database/seeds/01_seed.sql
```

> `01_schema.sql` elimina y vuelve a crear las tablas del proyecto. No ejecutarlo sobre una base con información que se quiera conservar.

## Credenciales y conexión

Las credenciales no se guardan en el repositorio. La aplicación Java tomará la conexión JDBC de variables de entorno o configuración externa, por ejemplo:

```text
ETHERWARE_DB_URL=jdbc:mariadb://localhost:3306/etherware
ETHERWARE_DB_USER=<usuario>
ETHERWARE_DB_PASSWORD=<contraseña>
```

El driver JDBC debe ser compatible con MariaDB 11.8. La base `etherware` requiere que un administrador la cree o conceda privilegios al usuario de la aplicación.

## Validación local

El esquema y la semilla fueron aplicados en MariaDB `11.8.6` durante la fase de base de datos. Se comprobaron:

- creación de las 12 tablas y carga idempotente de la semilla;
- llaves foráneas, unicidad y restricciones `CHECK` de estados, cantidades, stock y confirmaciones;
- cálculo automático de `detalle_pedidos.subtotal`;
- flujo de pedido, pago, ruta y entrega con actualización de estados.

La documentación de soporte está en:

- `docs/05-database/02-data-dictionary.csv`: diccionario de columnas.
- `docs/05-database/diagrams/01-er-model.md`: modelo ER y reglas.
- `docs/05-database/diagrams/02-er-model.png`: imagen exportada del modelo.
- `docs/12-decisions/ADR-002-motor-base-datos.md`: decisión del motor.
- `docs/12-decisions/ADR-004-reconciliacion-esquema-bd.md`: reconciliación del esquema.
