# Mapa de navegación

## 1. Principios

- El portal público es abierto y no exige registro.
- El portal privado requiere autenticación y muestra funciones según el rol.
- La navegación principal se organiza por módulos: M1 Inventario, M2 Pedidos y Entregas, M3 CRM/Leads y transversales.
- La interfaz es responsive: el portal público es mobile-first y el portal privado prioriza escritorio, con vista móvil para el Repartidor.

## 2. Portal público

```mermaid
flowchart LR
    A[Inicio] --> B[Catálogo]
    B --> C[Detalle del producto]
    C --> D[Carrito]
    D --> E[Checkout]
    E --> F[WhatsApp]
```

Pantallas:

1. Inicio.
2. Catálogo con búsqueda y filtros.
3. Detalle de producto.
4. Carrito.
5. Checkout con datos de contacto.
6. Confirmación y enlace a WhatsApp.

## 3. Portal privado

```mermaid
flowchart TD
    A[Inicio de sesión] --> B[Dashboard]
    B --> C[M1 Inventario]
    B --> D[M2 Pedidos y Entregas]
    B --> E[M3 CRM/Leads]
    B --> F[Usuarios y roles]
    C --> C1[Stock y movimientos]
    C --> C2[Alertas]
    C --> C3[Reportes PDF]
    D --> D1[Pedidos y pagos]
    D --> D2[Asignación de repartidores]
    D --> D3[Rutas y estados]
    E --> E1[Lista de leads]
    E --> E2[Segmentación]
    E --> E3[Contacto por WhatsApp]
```

## 4. Acceso por rol

| Pantalla | Administrador General | Encargado de Bodega | Coordinador Logístico | Vendedor | Repartidor |
|---|---|---|---|---|---|
| Dashboard | Sí | No | No | No | No |
| Inventario | Sí | Sí | No | No | No |
| Pedidos y pagos | Sí | No | Sí | Sí | No |
| Entregas y rutas | Sí | No | Sí | No | Sí |
| CRM/Leads | Sí | No | No | Sí | No |
| Usuarios y roles | Sí | No | No | No | No |
| Vista móvil de entregas | No | No | No | No | Sí |

## 5. Navegación del Repartidor

El Repartidor accede desde un dispositivo móvil a una vista simplificada con:

- Entregas asignadas.
- Detalle de la orden y dirección.
- Cambio de estado: En camino, Entregado o Fallido.
- Registro de confirmación o novedad.

## 6. Wireframes

Los wireframes de referencia están en `docs/06-ui-ux/wireframes/`:

- `01-catalog.png`
- `02-product-detail.png`
- `03-cart.png`
- `04-checkout.png`
- `05-login.png`
- `06-dashboard.png`
- `07-inventory.png`
- `08-orders.png`
- `09-mobile-courier.png`

## 7. Trazabilidad

- Catálogo: RF-013, RF-014, RF-015.
- Inventario: RF-001 a RF-004, RF-018.
- Pedidos y entregas: RF-005 a RF-009, RF-016.
- CRM: RF-010 a RF-012.
- Dashboard: RF-017.
- Usuarios y roles: RF-019.
