# Etherware — Descripción general

## 1. Descripción

Etherware™ es una plataforma híbrida para **Fresitas** que combina un catálogo web público con un sistema interno de gestión comercial, inventario, entregas y clientes potenciales. Su propósito es centralizar la operación que actualmente se reparte entre redes sociales, conversaciones de WhatsApp y registros manuales.

El sistema se organiza en tres módulos principales y tres componentes transversales:

| Componente | Propósito |
|---|---|
| **M1 Inventario** | Administrar productos vendibles e insumos, sus movimientos, existencias, alertas y reportes. |
| **M2 Pedidos y Entregas** | Registrar pedidos, validar pagos, asignar repartidores, planificar rutas y seguir la entrega. |
| **M3 CRM/Leads** | Registrar prospectos, segmentarlos y apoyar el contacto inicial por WhatsApp. |
| **Catálogo público** | Mostrar productos, gestionar el carrito y permitir el checkout por WhatsApp. |
| **Usuarios y roles** | Autenticar al personal interno y controlar el acceso según sus responsabilidades. |
| **Dashboard** | Presentar indicadores de ventas, inventario y operación. |

## 2. Problema que atiende

La operación de Fresitas necesita un punto único para consultar productos, recibir pedidos, validar pagos, controlar existencias y coordinar entregas. La dispersión de la información dificulta el seguimiento, produce errores de stock y limita la visibilidad del negocio. Etherware integra esos procesos en una aplicación web responsive.

## 3. Roles

### Roles internos

1. **Administrador General:** supervisa la operación, gestiona usuarios y consulta el dashboard.
2. **Encargado de Bodega:** registra movimientos, controla el stock y atiende las alertas de inventario.
3. **Coordinador Logístico:** asigna pedidos, repartidores y rutas, y supervisa las entregas.
4. **Vendedor:** registra pedidos, valida pagos y gestiona leads.
5. **Repartidor:** consulta sus entregas, actualiza estados y registra novedades.

### Actor externo

- **Cliente:** consulta el catálogo, arma un carrito y realiza un pedido por WhatsApp. No requiere registro ni autenticación en el portal público.

## 4. Flujo general

1. El cliente consulta el catálogo, agrega productos al carrito y envía el pedido por WhatsApp.
2. El sistema registra una pre-orden en estado **Pendiente de pago**.
3. El vendedor revisa el comprobante y valida el pago de forma manual.
4. Al aprobarse el pago, el pedido pasa a preparación y se descuenta el stock de los productos vendidos.
5. El Coordinador Logístico asigna un repartidor y una ruta.
6. El repartidor actualiza el estado de la entrega y registra la confirmación o la novedad.
7. El dashboard y los reportes consolidan la información de ventas, inventario y entregas.

## 5. Beneficios esperados

- Un solo canal para consultar el catálogo y registrar pedidos.
- Control trazable de pagos, stock, rutas y entregas.
- Alertas oportunas para evitar desabastecimiento.
- Información consolidada para la toma de decisiones.
- Roles definidos para proteger la información y separar responsabilidades.

## 6. Enfoque de trabajo

El proyecto se desarrolla de forma incremental: primero se estabiliza la documentación funcional y el modelo de datos; después se implementan los módulos y se validan con pruebas. El control de versiones se lleva en Git/GitHub y cada avance se registra con commits pequeños y descriptivos.

## 7. Alcance excluido

- Aplicación móvil nativa; la solución será web responsive.
- Pasarela de pago automática; la validación del pago es manual.
- Automatización masiva de mensajes o campañas de marketing.
- Módulos administrativos no relacionados con los procesos descritos.
