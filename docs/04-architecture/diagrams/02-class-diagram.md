# Diagrama de clases

## 1. Criterios del modelo

- El **Cliente** es un actor externo y no hereda de `Usuario`; los usuarios internos son quienes se autentican.
- Los roles internos se modelan con `Rol`: Administrador General, Encargado de Bodega, Coordinador Logístico, Vendedor y Repartidor.
- **Producto** e **Insumo** son clases distintas. El producto se vende; el insumo se utiliza para elaborar o empacar.
- Las cantidades son enteras.
- El pago se valida manualmente y se registra en `Pago`.
- Una entrega puede tener una ruta y un repartidor asignado.
- El modelo se implementará con JDBC y SQL; el diagrama no implica el uso de un ORM.

## 2. Diagrama

```mermaid
classDiagram
    class Rol {
        +int idRol
        +String nombre
        +String descripcion
    }

    class Usuario {
        +int idUsuario
        +String nombre
        +String email
        +String contrasenaHash
        +boolean activo
        +int idRol
        +iniciarSesion()
        +cerrarSesion()
    }

    class Cliente {
        +int idCliente
        +String nombre
        +String telefono
        +String direccion
        +String email
    }

    class Producto {
        +int idProducto
        +String nombre
        +String categoria
        +String unidad
        +int stockActual
        +int stockMinimo
        +Decimal precio
        +String imagenUrl
        +boolean activo
        +actualizarStock()
    }

    class Insumo {
        +int idInsumo
        +String nombre
        +String categoria
        +String unidad
        +int stockActual
        +int stockMinimo
        +Decimal costoUnitario
        +boolean activo
        +actualizarStock()
    }

    class MovimientoInventario {
        +int idMovimiento
        +String tipo
        +int cantidad
        +String nota
        +Date fecha
        +int idUsuario
        +int idProducto
        +int idInsumo
        +registrar()
    }

    class Pedido {
        +int idPedido
        +Date fechaCreacion
        +String estadoPago
        +String estadoEntrega
        +Decimal total
        +String enlaceWhatsApp
        +int idCliente
        +int idUsuario
        +calcularTotal()
        +cambiarEstado()
    }

    class DetallePedido {
        +int idDetalle
        +int cantidad
        +Decimal precioUnitario
        +Decimal subtotal
        +int idPedido
        +int idProducto
    }

    class Pago {
        +int idPago
        +Decimal monto
        +String estado
        +Date fechaValidacion
        +int idPedido
        +int idUsuario
        +validar()
    }

    class Ruta {
        +int idRuta
        +String nombre
        +Date fecha
        +int idUsuario
        +agregarPedido()
    }

    class Entrega {
        +int idEntrega
        +Date fechaAsignacion
        +String estado
        +String nombreRecibe
        +String novedad
        +Date fechaConfirmacion
        +int idPedido
        +int idRepartidor
        +int idRuta
        +actualizarEstado()
        +confirmar()
    }

    class Lead {
        +int idLead
        +String nombre
        +String telefono
        +String origen
        +String zona
        +String temperatura
        +String estado
        +Date ultimoContacto
        +int idUsuario
        +cambiarEstado()
    }

    Rol "1" --> "*" Usuario : asigna
    Usuario "1" --> "*" MovimientoInventario : registra
    Usuario "1" --> "*" Pedido : gestiona
    Usuario "1" --> "*" Pago : valida
    Usuario "1" --> "*" Ruta : planifica
    Usuario "1" --> "*" Entrega : reparte
    Usuario "1" --> "*" Lead : atiende
    Cliente "1" --> "*" Pedido : realiza
    Pedido "1" --> "*" DetallePedido : contiene
    Producto "1" --> "*" DetallePedido : incluido
    Pedido "1" --> "0..1" Pago : tiene
    Pedido "1" --> "0..1" Entrega : genera
    Ruta "1" --> "*" Entrega : agrupa
    Producto "0..1" --> "*" MovimientoInventario : afecta
    Insumo "0..1" --> "*" MovimientoInventario : afecta
```

## 3. Notas de implementación

- `Cliente` puede existir sin credenciales; el checkout público solo requiere sus datos de contacto.
- `MovimientoInventario` referencia un producto o un insumo, nunca ambos en el mismo registro.
- `Pago` y `Entrega` se separan del pedido para conservar el historial de validación y despacho.
- Los estados se manejan como valores controlados por la aplicación y se validan en la base de datos.
- Los métodos mostrados son conceptuales; en el código se implementarán con nombres y firmas consistentes con las convenciones del proyecto.

## 4. Trazabilidad

- Productos e insumos: RF-001, RF-002, RF-003.
- Pedidos y pagos: RF-005, RF-016.
- Entregas: RF-006, RF-007, RF-008, RF-009.
- Leads: RF-010, RF-011, RF-012.
- Usuarios y roles: RF-019.
