# Proceso de pedidos y entregas

## 1. Propósito

Describir el ciclo de un pedido desde el catálogo público hasta la entrega, incluyendo la validación manual del pago, la preparación, la asignación de repartidores y el registro de novedades.

## 2. Actores

- **Cliente:** arma el pedido en el catálogo y lo envía por WhatsApp.
- **Vendedor:** valida el pago y registra pedidos.
- **Coordinador Logístico:** asigna repartidores y rutas.
- **Repartidor:** actualiza el estado de la entrega y registra novedades.
- **Administrador General:** supervisa el proceso.

## 3. Estados del pedido

| Estado | Descripción |
|---|---|
| **Pendiente de pago** | El pedido fue creado y espera la validación del comprobante. |
| **Pago validado** | El vendedor aprobó el pago. |
| **En preparación** | El pedido se está alistando para despacho. |
| **Asignada** | El pedido tiene un repartidor asignado. |
| **En camino** | El repartidor inició el desplazamiento. |
| **Entregado** | La entrega fue confirmada. |
| **Fallido** | No se pudo completar la entrega; se registra el motivo. |
| **Reprogramado** | La entrega se reprograma para otra fecha. |
| **Cancelado** | El pago fue rechazado o el pedido se anuló. |

## 4. Reglas del proceso

1. El pedido nace como **Pendiente de pago** cuando el cliente envía el checkout por WhatsApp.
2. Solo el Vendedor o el Administrador General pueden validar o rechazar un pago.
3. El stock de productos se descuenta cuando el pago es aprobado, no cuando se crea la pre-orden.
4. Si el pago se rechaza, el pedido queda **Cancelado** y se registra el motivo.
5. Solo el Coordinador Logístico o el Administrador General asignan repartidores.
6. El repartidor solo puede actualizar las entregas que tiene asignadas.
7. Una entrega fallida debe registrar el motivo y puede marcarse como **Reprogramada**.
8. La confirmación de entrega registra el nombre de quien recibe, la fecha, la hora y una nota opcional.
9. El dashboard refleja los cambios de estado sin necesidad de actualización manual.

## 5. Flujo principal

```mermaid
flowchart TD
    A[Cliente arma el carrito] --> B[Checkout por WhatsApp]
    B --> C[Pre-orden: Pendiente de pago]
    C --> D[Vendedor revisa el comprobante]
    D --> E{¿Pago válido?}
    E -- No --> F[Cancelar pedido y registrar motivo]
    E -- Sí --> G[Pago validado y descuento de stock]
    G --> H[En preparación]
    H --> I[Asignar repartidor]
    I --> J[Asignada]
    J --> K[Planificar ruta]
    K --> L[En camino]
    L --> M{¿Entrega exitosa?}
    M -- Sí --> N[Confirmar entrega]
    M -- No --> O[Registrar novedad]
    O --> P{¿Se reprograma?}
    P -- Sí --> Q[Reprogramado]
    P -- No --> R[Fallido]
    N --> S[Entregado]
```

## 6. Flujos alternativos

- **Pago rechazado:** se cancela la orden y se libera cualquier reserva.
- **Pedido sin stock suficiente:** se informa al vendedor antes de confirmar la orden.
- **Repartidor no disponible:** el coordinador reasigna la entrega.
- **Entrega fallida:** se registra el motivo y se decide si se reprograma o se cancela.
- **Cambio de estado no autorizado:** el sistema rechaza la operación y conserva el estado anterior.

## 7. Pantallas relacionadas

- Checkout público.
- Lista de pedidos.
- Detalle y validación de pago.
- Asignación de repartidor.
- Ruta de entrega.
- Vista móvil del repartidor.
- Dashboard de entregas.

## 8. Trazabilidad

- Requisitos: RF-005, RF-006, RF-007, RF-008, RF-009, RF-016.
- Historias: US-ENT-01 a US-ENT-06, US-CAT-03.
- Casos de uso: CU-CAT-01, CU-CAT-02, CU-PED-01, CU-PED-02, CU-LOG-01, CU-REP-01 y CU-REP-02.
