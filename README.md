# Etherware

Etherware es una plataforma de gestión para **Fresitas** que integra un catálogo público, la operación comercial y el control interno del negocio en un solo sistema.

## Alcance

- **M1 Inventario:** productos vendibles e insumos, entradas y salidas, stock, alertas y reportes.
- **M2 Pedidos y Entregas:** órdenes de venta, validación manual de pagos, asignación de repartidores, rutas y estados de entrega.
- **M3 CRM/Leads:** registro de prospectos, segmentación y contacto inicial por WhatsApp.
- **Transversales:** catálogo público con carrito y checkout por WhatsApp, autenticación con roles y dashboard de indicadores.

## Roles

El portal privado atiende a cinco roles internos: Administrador General, Encargado de Bodega, Coordinador Logístico, Vendedor y Repartidor. El portal público está dirigido al Cliente, que puede consultar el catálogo y realizar un pedido sin registro obligatorio.

## Stack

- Java 17 LTS y Maven.
- JDBC para el acceso a datos y Jakarta Servlets/JSP para la capa web.
- Apache Tomcat 10.1.
- HTML5, CSS3 y JavaScript para la interfaz.
- MariaDB 11.8 como motor relacional (ADR-002), con esquema en `database/sql/01_schema.sql` y semillas en `database/seeds/01_seed.sql`.
- Git y GitHub para el control de versiones.

## Estructura del repositorio

```text
docs/                  Documentación funcional, técnica y decisiones
src/frontend/          Prototipo web existente
src/backend/           Backend Java en construcción
database/              Scripts y artefactos de base de datos
tests/                 Pruebas del proyecto
```

## Cómo revisar el prototipo

El prototipo frontend se encuentra en `src/frontend/`. Se puede abrir `src/frontend/index.html` en el navegador o servir la carpeta con un servidor estático local.

## Estado

La documentación funcional y técnica está unificada. El prototipo frontend existe como referencia visual; el esquema de base de datos está definido y validado localmente, y el backend Java se implementará en las siguientes fases.
