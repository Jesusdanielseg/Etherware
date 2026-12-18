# Etherware - Backend web

Aplicación web de gestión para **Fresitas** construida con Java 17, Maven, JDBC plano, Jakarta Servlets/JSP, JSTL y Apache Tomcat 10.1. La interfaz se apoya en HTML5, CSS3 y JavaScript sin frameworks.

Repositorio del proyecto: <https://github.com/Jesusdanielseg/Etherware>

## Funcionalidades

- **Inventario:** CRUD de productos e insumos, consulta de movimientos (entradas, salidas y devoluciones), alertas de stock mínimo y reporte de inventario en pantalla, PDF y XLSX.
- **Pedidos y entregas:** creación de pedidos con detalle de productos, validación manual de pagos, asignación de repartidores, rutas con orden de visita, control de entrega por el repartidor y registro de novedades.
- **CRM / Leads:** CRUD de prospectos, filtros por zona, temperatura y estado, y contacto inicial por WhatsApp.
- **Catálogo público:** consulta de productos activos, carrito de compras en sesión y checkout sin registro con confirmación y envío del pedido por WhatsApp.
- **Seguridad:** autenticación con sesión HTTP, contraseñas con PBKDF2-HMAC-SHA256 y control de acceso por rol.
- **Dashboard:** indicadores de ventas, pedidos, pagos pendientes, entregas, leads y alertas de inventario.

## Roles y permisos

| Id | Rol | Acceso principal |
|----|-----|------------------|
| 1 | Administrador General | Todas las secciones privadas y gestión de usuarios |
| 2 | Encargado de Bodega | `/inventario/*` |
| 3 | Coordinador Logístico | `/pedidos/*` |
| 4 | Vendedor | `/pedidos/*` y `/crm/*` |
| 5 | Repartidor | `/repartidor/*` |

El catálogo y el checkout son públicos. La validación de pagos está restringida a Administrador y Vendedor; la asignación de entregas y la gestión de rutas, a Administrador y Coordinador Logístico.

## Requisitos

- JDK 17
- Maven 3.9+
- Apache Tomcat 10.1
- MariaDB 11.8 (compatible con MySQL)

## Base de datos

Los scripts se encuentran en la raíz del repositorio, en `database/`:

```bash
mariadb -u root -p < database/sql/00_database.sql
mariadb -u root -p etherware < database/sql/01_schema.sql
mariadb -u root -p etherware < database/seeds/01_seed.sql
```

Cree un usuario de aplicación con permisos sobre la base `etherware` y suministre sus credenciales únicamente mediante variables de entorno o propiedades del sistema.

## Configuración

| Variable de entorno | Propiedad del sistema | Uso | Valor por defecto |
|---------------------|-----------------------|-----|-------------------|
| `ETHERWARE_DB_URL` | `etherware.db.url` | URL JDBC de MariaDB | `jdbc:mariadb://127.0.0.1:3306/etherware?useUnicode=true&characterEncoding=utf8` |
| `ETHERWARE_DB_USER` | `etherware.db.user` | Usuario de base de datos | Obligatorio |
| `ETHERWARE_DB_PASSWORD` | `etherware.db.password` | Contraseña de base de datos | Vacío |
| `ETHERWARE_WHATSAPP` o `ETHERWARE_WHATSAPP_NUMERO` | `etherware.whatsapp` | Número de WhatsApp de Fresitas | `573001234567` |

No se almacenan credenciales reales en el repositorio.

## Compilación y pruebas

```bash
cd src/backend
mvn test
mvn package
```

El artefacto desplegable se genera en `target/etherware-backend.war`. Las pruebas unitarias cubren validaciones de entrada, hash de contraseñas, enlaces de WhatsApp y exportación XLSX.

## Despliegue en Tomcat

1. Copie `target/etherware-backend.war` en `$CATALINA_HOME/webapps/`.
2. Defina las variables de entorno de base de datos antes de iniciar Tomcat; por ejemplo, en `bin/setenv.sh`:
   ```bash
   export ETHERWARE_DB_USER="usuario_etherware"
   export ETHERWARE_DB_PASSWORD="clave_segura"
   export ETHERWARE_WHATSAPP="573001234567"
   ```
3. Inicie Tomcat y abra `http://localhost:8080/etherware-backend/catalogo`.

### Primer usuario administrador

La semilla no incluye usuarios. Con la base de datos creada, cree el primer Administrador General desde la carpeta `src/backend`:

```bash
ETHERWARE_DB_USER="usuario_etherware" \
ETHERWARE_DB_PASSWORD="clave_segura" \
ETHERWARE_ADMIN_EMAIL="admin@fresitas.local" \
ETHERWARE_ADMIN_PASSWORD="UnaClaveSegura2026" \
ETHERWARE_ADMIN_NOMBRE="Administrador General" \
mvn -q compile exec:java -Dexec.mainClass=com.etherware.seguridad.util.CrearAdministrador
```

Luego inicie sesión en `/login` y cree los demás usuarios desde `/usuarios`. Las contraseñas deben tener entre 8 y 72 caracteres, con al menos una letra y un número.

## Rutas principales

| Ruta | Descripción |
|------|-------------|
| `/catalogo`, `/carrito`, `/checkout` | Portal público y checkout |
| `/login`, `/logout` | Inicio y cierre de sesión |
| `/dashboard` | Indicadores (Administrador) |
| `/inventario/productos`, `/inventario/insumos` | CRUD de inventario |
| `/inventario/movimientos` | Registro y consulta de movimientos |
| `/inventario/reporte` | Reporte HTML, PDF (`formato=pdf`) y XLSX (`formato=xlsx`) |
| `/pedidos`, `/pedidos/nuevo`, `/pedidos/ver?id=` | Gestión de pedidos |
| `/pedidos/rutas` | Rutas de entrega |
| `/repartidor/entregas` | Entregas del repartidor autenticado |
| `/crm` | Gestión de leads |
| `/usuarios` | Gestión de usuarios (Administrador) |

## Estructura del código

```text
src/backend/
├── pom.xml
└── src/
    ├── main/java/com/etherware/
    │   ├── comun/       Utilidades, filtro de seguridad, conexión JDBC y exportador XLSX
    │   ├── seguridad/   Roles, usuarios, login, logout y administración de usuarios
    │   ├── inventario/  Productos, insumos, movimientos, reportes y PDF
    │   ├── pedidos/     Clientes, pedidos, pagos, entregas, rutas y repartidor
    │   ├── crm/         Leads y contacto por WhatsApp
    │   ├── dashboard/   Indicadores del negocio
    │   └── catalogo/    Catálogo público, carrito y checkout
    ├── main/webapp/     Vistas JSP, recursos CSS/JS/imágenes y web.xml
    └── test/java/       Pruebas unitarias JUnit 5
```

## Reglas de negocio relevantes

- El stock solo cambia por movimientos de inventario; un producto o insumo nuevo inicia con stock cero.
- Al crear un pedido se valida la disponibilidad sin descontar stock. La aprobación del pago descuenta el stock y registra las salidas en la misma transacción.
- El rechazo de un pago exige una observación y deja el pedido cancelado.
- Un pedido requiere pago validado y estar en preparación para asignar un repartidor.
- Las rutas agrupan entregas de un mismo repartidor con un orden de visita único.
- El repartidor gestiona sus propias entregas: iniciar, confirmar con nombre de quien recibe o reportar novedad con descripción obligatoria.
- Los enlaces de WhatsApp se construyen con `https://wa.me/` y respetan el límite de 500 caracteres del campo de base de datos.
