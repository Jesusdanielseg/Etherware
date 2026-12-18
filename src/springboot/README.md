# Etherware - API REST Spring Boot

Aplicación web de gestión para **Fresitas** construida con Java 17, Spring Boot 3.3.13, Spring Web, Spring Data JPA, Hibernate, Bean Validation y MariaDB. Expone una API REST e integra una interfaz de página única (SPA) en HTML5, CSS3 y JavaScript sin frameworks.

Repositorio del proyecto: <https://github.com/Jesusdanielseg/Etherware>

## Funcionalidades

- **Inventario:** CRUD de productos e insumos, movimientos de entrada, salida y devolución, alertas de stock mínimo, y reporte de inventario en pantalla, PDF y XLSX.
- **Pedidos y entregas:** creación de pedidos con detalle de productos, validación manual de pagos, asignación de repartidores, rutas con orden de visita, control de entregas por el repartidor y registro de novedades.
- **CRM / Leads:** CRUD de prospectos, filtros por zona, temperatura y estado, y enlace de contacto por WhatsApp.
- **Catálogo público:** consulta de productos activos, carrito de compras en el navegador y checkout sin registro con envío del pedido por WhatsApp.
- **Seguridad:** autenticación con sesión HTTP, contraseñas con PBKDF2-HMAC-SHA256, interceptor de sesión y autorización por rol mediante la anotación `@RequiereRol`.
- **Dashboard:** indicadores de ventas, pedidos, pagos pendientes, entregas, leads, alertas de inventario y productos más vendidos.

## Arquitectura

| Capa | Tecnología |
|------|------------|
| Lenguaje y build | Java 17, Maven 3.9+ |
| Framework web | Spring Boot 3.3.13, Spring Web MVC |
| Persistencia | Spring Data JPA, Hibernate, JDBC MariaDB |
| Validación | Jakarta Bean Validation |
| Sesión y acceso | Sesión HTTP, interceptor propio y `@RequiereRol` |
| Documentos | PDFBox 2.0.31, XLSX generado con ZIP/XML |
| Interfaz | SPA estática con HTML5, CSS3 y JavaScript |

El proyecto no utiliza Spring Security, Spring Cloud, WebFlux, Docker ni Lombok.

## Roles y permisos

| Id | Rol | Acceso principal |
|----|-----|------------------|
| 1 | Administrador General | Todas las secciones privadas y gestión de usuarios |
| 2 | Encargado de Bodega | Inventario: productos, insumos, movimientos, alertas y reportes |
| 3 | Coordinador Logístico | Pedidos, pagos, repartidores, rutas y entregas |
| 4 | Vendedor | Pedidos, validación de pagos y CRM |
| 5 | Repartidor | Bandeja de entregas propias, inicio, confirmación y novedades |

El catálogo y el checkout son públicos y no requieren autenticación. La validación de pagos está restringida a Administrador y Vendedor; la gestión de rutas y la asignación de repartidores, a Administrador y Coordinador Logístico.

## Requisitos

- JDK 17
- Maven 3.9+
- MariaDB 11.8 (compatible con MySQL)

## Base de datos

El proyecto reutiliza el esquema de 12 tablas y los catálogos iniciales del repositorio. Los scripts están en `database/`:

```bash
mariadb -u root -p < database/sql/00_database.sql
mariadb -u root -p etherware < database/sql/01_schema.sql
mariadb -u root -p etherware < database/seeds/01_seed.sql
```

Hibernate está configurado con `ddl-auto=none`, por lo que no modifica el esquema. Cree un usuario de aplicación con permisos sobre la base `etherware` y suministre sus credenciales únicamente mediante variables de entorno o propiedades del sistema.

### Primer usuario administrador

La semilla no incluye usuarios. Con la base de datos creada, genere el primer Administrador General con la utilidad del backend JDBC incluido en el repositorio. Desde `src/backend`:

```bash
ETHERWARE_DB_URL="jdbc:mariadb://127.0.0.1:3306/etherware?useUnicode=true&characterEncoding=utf8" \
ETHERWARE_DB_USER="usuario_etherware" \
ETHERWARE_DB_PASSWORD="clave_segura" \
ETHERWARE_ADMIN_EMAIL="admin@fresitas.local" \
ETHERWARE_ADMIN_PASSWORD="UnaClaveSegura2026" \
ETHERWARE_ADMIN_NOMBRE="Administrador General" \
mvn -q compile exec:java -Dexec.mainClass=com.etherware.seguridad.util.CrearAdministrador
```

Los demás usuarios se crean desde la sección **Usuarios** de la aplicación. Las contraseñas deben tener entre 8 y 72 caracteres, con al menos una letra y un número.

## Configuración

| Variable de entorno | Propiedad del sistema | Uso | Valor por defecto |
|---------------------|-----------------------|-----|-------------------|
| `SERVER_PORT` | `server.port` | Puerto HTTP de la aplicación | `8081` |
| `ETHERWARE_DB_URL` | `spring.datasource.url` | URL JDBC de MariaDB | `jdbc:mariadb://127.0.0.1:3306/etherware?useUnicode=true&characterEncoding=utf8` |
| `ETHERWARE_DB_USER` | `spring.datasource.username` | Usuario de base de datos | Obligatorio |
| `ETHERWARE_DB_PASSWORD` | `spring.datasource.password` | Contraseña de base de datos | Vacío |
| `ETHERWARE_WHATSAPP` o `ETHERWARE_WHATSAPP_NUMERO` | `etherware.whatsapp` | Número de WhatsApp de Fresitas | `573001234567` |

La sesión expira tras 20 minutos de inactividad. No se almacenan credenciales reales en el repositorio.

Ejemplo de ejecución local:

```bash
export ETHERWARE_DB_USER="usuario_etherware"
export ETHERWARE_DB_PASSWORD="clave_segura"
export ETHERWARE_WHATSAPP="573001234567"
mvn spring-boot:run
```

La aplicación queda disponible en `http://localhost:8081/`. Para cambiar el puerto:

```bash
SERVER_PORT=8082 mvn spring-boot:run
```

## Compilación y pruebas

```bash
cd src/springboot
mvn test
mvn package
```

El artefacto se genera en `target/etherware-springboot-1.0.0.jar` y se ejecuta con:

```bash
java -jar target/etherware-springboot-1.0.0.jar
```

Las 34 pruebas unitarias cubren validaciones de entrada, hash de contraseñas, enlaces de WhatsApp, exportación XLSX, reporte PDF y reglas de los servicios de autenticación y CRM.

## API REST

| Método y ruta | Descripción |
|---------------|-------------|
| `GET /api/public/catalogo`, `/api/public/config` | Catálogo público y configuración visible |
| `POST /api/public/pedidos` | Checkout público |
| `GET /api/public/pedidos/{id}` | Consulta del pedido confirmado |
| `POST /api/auth/login`, `/api/auth/logout` | Inicio y cierre de sesión |
| `GET /api/auth/sesion` | Usuario autenticado y rol |
| `GET /api/dashboard` | Indicadores del negocio |
| `GET/POST /api/inventario/productos`, `GET/POST /api/inventario/insumos` | Gestión de inventario |
| `DELETE /api/inventario/productos/{id}`, `/api/inventario/insumos/{id}` | Eliminación lógica |
| `GET/POST /api/inventario/movimientos`, `GET /api/inventario/alertas` | Movimientos y alertas |
| `GET /api/inventario/reporte`, `/reporte/pdf`, `/reporte/xlsx` | Reporte de inventario |
| `GET/POST /api/pedidos`, `GET /api/pedidos/{id}` | Gestión de pedidos |
| `POST /api/pedidos/validar-pago` | Aprobar o rechazar pago |
| `POST /api/pedidos/asignar` | Asignar repartidor |
| `GET/POST /api/pedidos/rutas`, `POST /rutas/agregar`, `POST /rutas/ordenar` | Gestión de rutas |
| `GET/POST /api/crm/leads`, `POST /api/crm/leads/contactar` | CRM y contacto por WhatsApp |
| `GET/POST /api/usuarios`, `PUT /api/usuarios/{id}`, `POST /{id}/estado` | Gestión de usuarios |
| `GET /api/repartidor/entregas`, `POST /iniciar`, `/confirmar`, `/novedad` | Entregas del repartidor |

La SPA se sirve desde la raíz `/` y utiliza enrutamiento por hash (`#/catalogo`, `#/login`, `#/dashboard`, `#/inventario/productos`, `#/pedidos`, `#/rutas`, `#/crm`, `#/usuarios`, `#/repartidor`, entre otras).

## Estructura del código

```text
src/springboot/
├── pom.xml
└── src/
    ├── main/java/com/etherware/springboot/
    │   ├── configuracion/  Interceptor de sesión y configuración web
    │   ├── controlador/    Controladores REST y manejo de errores
    │   ├── dto/            Objetos de transferencia y respuestas
    │   ├── entidad/        Entidades JPA del dominio
    │   ├── repositorio/    Repositorios Spring Data JPA
    │   ├── servicio/       Reglas de negocio y transacciones
    │   ├── seguridad/      Anotación @RequiereRol y contexto de sesión
    │   └── util/           Validaciones, hash, PDF, XLSX y WhatsApp
    ├── main/resources/
    │   ├── application.properties
    │   └── static/         SPA: index.html, CSS, JS e imágenes
    └── test/java/          Pruebas unitarias JUnit 5 y Mockito
```

## Reglas de negocio relevantes

- Productos e insumos son entidades distintas; las cantidades son enteras y los nuevos registros inician con stock cero.
- El stock solo cambia por movimientos de inventario; al crear un pedido se valida la disponibilidad sin descontar stock.
- La aprobación manual del pago descuenta el stock y registra las salidas en la misma transacción.
- El rechazo de un pago exige una observación y deja el pedido cancelado.
- Un pedido requiere pago validado y estar en preparación para asignar un repartidor.
- Las rutas agrupan entregas de un mismo repartidor con un orden de visita único.
- El repartidor solo gestiona sus propias entregas: iniciar, confirmar con nombre de quien recibe o reportar novedad con descripción obligatoria.
- Los enlaces de WhatsApp se construyen con `https://wa.me/` y respetan el límite de 500 caracteres del campo de base de datos.
- Un usuario no puede desactivarse a sí mismo ni cambiar su propio rol.
