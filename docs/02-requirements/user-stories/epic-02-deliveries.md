# Épica 02 — Pedidos y entregas

## Descripción

Gestionar el ciclo completo de un pedido: registro de la orden, validación manual del pago, preparación, asignación de repartidor, planificación de ruta, seguimiento del estado y confirmación de la entrega.

**Módulo:** M2 Pedidos y Entregas

**Requisitos:** RF-005, RF-006, RF-007, RF-008, RF-009, RF-016

---

## US-ENT-01 — Registrar una orden de venta

**Como** Vendedor o Coordinador Logístico

**Quiero** registrar una orden con los productos solicitados por un cliente

**Para** iniciar el proceso de pago, preparación y entrega.

**Criterios de aceptación:**

- Se puede asociar un lead existente o registrar un cliente nuevo con nombre, teléfono y dirección.
- Se seleccionan productos del catálogo y se registran cantidades enteras.
- El sistema calcula el total de la orden.
- La orden se crea en estado **Pendiente de pago**.
- El stock no se descuenta hasta que el pago sea validado.
- Si no hay stock suficiente, el sistema lo advierte antes de guardar.

**Trazabilidad:** RF-005, US-ENT-01.

---

## US-ENT-02 — Validar el pago de una orden

**Como** Vendedor

**Quiero** revisar el comprobante de pago enviado por el cliente

**Para** aprobar o rechazar la orden de forma manual.

**Criterios de aceptación:**

- La orden muestra los datos del cliente, los productos, el total y el estado del pago.
- El vendedor puede consultar el comprobante recibido por WhatsApp.
- Al aprobar el pago, la orden pasa a **Pago validado** y luego a **En preparación**.
- Al aprobar el pago, se descuenta del stock la cantidad de productos vendidos.
- Al rechazar el pago, la orden se marca como **Cancelada** y se registra el motivo.
- Solo el Vendedor o el Administrador General pueden validar el pago.

**Trazabilidad:** RF-016, RF-005, US-ENT-02.

---

## US-ENT-03 — Asignar un repartidor

**Como** Coordinador Logístico

**Quiero** asignar una o varias órdenes a un repartidor

**Para** organizar el despacho de los pedidos.

**Criterios de aceptación:**

- Se muestran las órdenes en estado **En preparación** o **Pendiente de asignación**.
- El selector incluye únicamente usuarios con rol Repartidor.
- Se pueden seleccionar varias órdenes para un mismo repartidor.
- La orden queda en estado **Asignada** y muestra el repartidor responsable.
- El repartidor puede consultar las órdenes que tiene asignadas.

**Trazabilidad:** RF-006, US-ENT-03.

---

## US-ENT-04 — Planificar una ruta de entrega

**Como** Coordinador Logístico

**Quiero** agrupar y ordenar las entregas de un repartidor

**Para** definir un recorrido básico y evitar desplazamientos innecesarios.

**Criterios de aceptación:**

- Se puede crear una ruta con nombre, fecha y repartidor.
- Se agregan órdenes asignadas al repartidor en el orden de visita.
- La ruta muestra el número de entregas y el estado general.
- Se puede modificar el orden de las paradas antes de iniciar la ruta.
- La ruta no calcula automáticamente distancias ni tiempos de tráfico.

**Trazabilidad:** RF-007, US-ENT-04.

---

## US-ENT-05 — Actualizar el estado de una entrega

**Como** Repartidor

**Quiero** cambiar el estado de la entrega desde mi teléfono

**Para** mantener informados al coordinador y al negocio.

**Criterios de aceptación:**

- El repartidor solo puede actualizar las entregas que tiene asignadas.
- Los estados permitidos son **En camino**, **Entregado** y **Fallido**.
- Cada cambio registra la fecha y la hora.
- Al marcar **Fallido**, se solicita el motivo de la novedad.
- El Coordinador Logístico puede consultar el estado actualizado.

**Trazabilidad:** RF-008, US-ENT-05.

---

## US-ENT-06 — Confirmar la entrega o registrar una novedad

**Como** Repartidor

**Quiero** confirmar la entrega con un registro digital o registrar una novedad

**Para** dejar constancia de que el pedido fue recibido o de lo que impidió entregarlo.

**Criterios de aceptación:**

- Al confirmar una entrega, se registra el nombre de quien recibe y una nota opcional.
- El sistema guarda la fecha y la hora de la confirmación.
- Si la entrega falla, se registra el motivo y la orden queda como **Fallida** o **Reprogramada**.
- La confirmación y la novedad son visibles para el Coordinador Logístico.
- No se solicita firma electrónica ni documento externo obligatorio.

**Trazabilidad:** RF-009, US-ENT-06.
