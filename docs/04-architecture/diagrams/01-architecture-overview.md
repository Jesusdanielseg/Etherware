# Arquitectura general

## 1. Enfoque

Etherware se construye como una aplicación web Java organizada con el patrón **MVC simple**:

- **Vista:** JSP, HTML5, CSS3 y JavaScript.
- **Controlador:** Jakarta Servlets que reciben las solicitudes HTTP y coordinan la operación.
- **Modelo:** clases de dominio y DAO que representan y persisten los datos.
- **Persistencia:** JDBC con SQL explícito sobre una base de datos relacional.

La aplicación se ejecuta en Apache Tomcat 10.1 y se empaqueta como archivo WAR con Maven. El portal público y el privado se sirven desde la misma aplicación web, con sesiones del servidor para el personal interno.

## 2. Capas

| Capa | Responsabilidad | Tecnología |
|---|---|---|
| Presentación | Formularios, tablas, navegación y mensajes al usuario | JSP, HTML5, CSS3, JavaScript |
| Control | Atender solicitudes, validar datos de entrada y decidir la vista o redirección | Jakarta Servlets |
| Dominio y servicios | Reglas de negocio, cálculos y coordinación de operaciones | Clases Java |
| Persistencia | Consultas, transacciones y mapeo de resultados | JDBC, DAO, SQL |
| Datos | Almacenamiento relacional | MariaDB 11.8 (ADR-002) |
| Servicios externos | Enlace de WhatsApp para pedidos y contacto | WhatsApp Web / `wa.me` |

## 3. Módulos

- **M1 Inventario:** productos, insumos, movimientos, stock, alertas y reportes.
- **M2 Pedidos y Entregas:** pedidos, pagos manuales, repartidores, rutas y estados.
- **M3 CRM/Leads:** prospectos, segmentación y contacto por WhatsApp.
- **Transversal Catálogo:** consulta pública, carrito y checkout.
- **Transversal Usuarios/Roles:** autenticación y autorización.
- **Transversal Dashboard:** indicadores de ventas, inventario y entregas.

## 4. Flujo de una solicitud

1. El navegador envía una solicitud HTTP a Tomcat.
2. Un Servlet verifica la sesión y el rol cuando la ruta es privada.
3. El Servlet valida los datos y llama al servicio o DAO correspondiente.
4. El DAO ejecuta la operación con JDBC dentro de una transacción cuando aplica.
5. El Servlet redirige a una JSP o devuelve una respuesta con el resultado.
6. La vista presenta la información y los mensajes de validación.

```mermaid
flowchart LR
    U[Cliente o usuario interno] -->|HTTP| T[Tomcat 10.1]
    T --> S[Servlets / Controladores]
    S --> D[Servicios y reglas de negocio]
    D --> A[DAOs con JDBC]
    A --> BD[(MariaDB 11.8)]
    S --> J[JSP y vistas HTML]
    J --> U
    S --> W[WhatsApp Web / wa.me]
```

## 5. Decisiones técnicas

- **Java 17 LTS** y **Maven** para compilar y empaquetar.
- **Jakarta Servlets/JSP** sobre Tomcat 10.1.
- **JDBC plano** para las operaciones de datos, con `PreparedStatement` y cierre de recursos.
- **Sesiones del servidor** para el portal privado; el Cliente público no se autentica.
- **Validación en servidor** además de las comprobaciones básicas del navegador.
- **Transacciones** para movimientos de inventario, pagos y operaciones que afectan varias tablas.
- **Reportes PDF** generados en el servidor con una librería Java que se definirá en la implementación.
- **Git/GitHub** para el control de versiones.

## 6. Organización del código

```text
src/backend/
├── src/main/java/com/etherware/
│   ├── comun/          Utilidades, conexión y sesión
│   ├── inventario/     Modelo, DAO y servlets de M1
│   ├── pedidos/        Modelo, DAO y servlets de M2
│   ├── crm/            Modelo, DAO y servlets de M3
│   ├── catalogo/       Catálogo público y carrito
│   ├── usuarios/       Autenticación y roles
│   └── dashboard/      Indicadores
└── src/main/webapp/
    ├── WEB-INF/views/  JSP del portal privado
    ├── css/            Estilos
    ├── js/             Validaciones y comportamiento
    └── index.jsp       Punto de entrada público
```

La estructura exacta se ajustará al crear el proyecto Maven, manteniendo la separación por módulo y una capa común para conexión y utilidades.

## 7. Calidad y seguridad

- Las contraseñas se almacenan con hash y sal.
- Las credenciales de base de datos se leen de variables de entorno o configuración externa.
- Las rutas privadas validan sesión y rol en el servidor.
- Los formularios validan campos obligatorios, longitudes, fechas, números y formatos.
- Las operaciones que modifican varias tablas usan transacciones.
- Los errores se registran para diagnóstico y se muestran al usuario con mensajes comprensibles.

## 8. Documentos relacionados

- Casos de uso: `04-use-case.md`.
- Diagrama de clases: `02-class-diagram.md`.
- Despliegue: `03-deployment-diagram.md`.
- Requisitos y trazabilidad: `docs/02-requirements/`.
- Procesos: `docs/03-processes/`.
- Decisiones: `docs/12-decisions/`.
- Base de datos: `docs/05-database/` y `database/README.md`.
