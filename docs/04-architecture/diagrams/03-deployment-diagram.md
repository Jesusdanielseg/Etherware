# Diagrama de despliegue

## 1. Enfoque

La aplicación se despliega como un archivo WAR sobre Apache Tomcat 10.1. El navegador del Cliente o del usuario interno se comunica por HTTP/HTTPS con Tomcat; la aplicación accede a la base de datos relacional mediante JDBC.

Para el entorno local de desarrollo se puede ejecutar Tomcat y la base de datos en la misma máquina. En un entorno de producción, la base de datos y el servidor de aplicaciones pueden ubicarse en hosts separados dentro de la misma red privada.

## 2. Topología

```mermaid
flowchart TB
    subgraph Clientes
        C[Cliente - navegador móvil o escritorio]
        E[Empleado interno - navegador]
    end

    subgraph Aplicacion[Servidor de aplicaciones]
        T[Apache Tomcat 10.1]
        W[Etherware WAR]
        T --> W
    end

    subgraph Datos[Servidor de base de datos]
        DB[(MariaDB 11.8)]
    end

    WA[WhatsApp Web / wa.me]

    C -->|HTTPS| T
    E -->|HTTPS| T
    W -->|JDBC| DB
    C -->|Enlace de pedido| WA
    E -->|Contacto manual| WA
```

## 3. Componentes

| Componente | Responsabilidad |
|---|---|
| Navegador del Cliente | Consultar catálogo, carrito y checkout; abrir WhatsApp. |
| Navegador del empleado | Acceder al portal privado según su rol. |
| Tomcat 10.1 | Ejecutar la aplicación Java, gestionar sesiones y servir JSP/HTML. |
| Aplicación Etherware | Controladores, reglas de negocio, DAO y generación de reportes. |
| Base de datos | Persistir usuarios, productos, insumos, pedidos, pagos, entregas y leads. |
| WhatsApp | Canal externo para enviar pedidos y contactar leads; no reemplaza la validación interna. |

## 4. Requisitos del entorno

- JDK 17.
- Maven 3.9 o superior.
- Apache Tomcat 10.1.
- MariaDB 11.8 (ADR-002).
- Driver JDBC compatible con MariaDB 11.8.
- Variables de entorno para la URL de conexión, usuario y contraseña.

## 5. Despliegue local

1. Crear la base `etherware` con `database/sql/00_database.sql`, aplicar `database/sql/01_schema.sql` y cargar `database/seeds/01_seed.sql` según `database/README.md`.
2. Configurar las variables de entorno de conexión.
3. Compilar el proyecto con Maven y generar el WAR.
4. Copiar el WAR en el directorio de despliegue de Tomcat.
5. Iniciar Tomcat y abrir la aplicación en el navegador.
6. Verificar el acceso público y el inicio de sesión del personal interno.

## 6. Consideraciones de producción

- Usar HTTPS para proteger credenciales y datos de clientes.
- Mantener la base de datos en una red privada y limitar el acceso al usuario de la aplicación.
- Programar copias de seguridad periódicas.
- Configurar el cierre de sesión por inactividad.
- Revisar los registros de errores sin exponer detalles técnicos al usuario.
- Mantener separadas las credenciales de desarrollo y producción.

## 7. Relación con otros documentos

- Arquitectura general: `01-architecture-overview.md`.
- Modelo de clases: `02-class-diagram.md`.
- Casos de uso: `04-use-case.md`.
- Decisiones de base de datos: `docs/12-decisions/ADR-002-motor-base-datos.md` y `ADR-004-reconciliacion-esquema-bd.md`.
