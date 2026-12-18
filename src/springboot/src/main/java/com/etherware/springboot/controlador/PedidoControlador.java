package com.etherware.springboot.controlador;

import com.etherware.springboot.config.RequiereRol;
import com.etherware.springboot.dto.Peticiones.Asignar;
import com.etherware.springboot.dto.Peticiones.PedidoGuardar;
import com.etherware.springboot.dto.Peticiones.RutaEntregas;
import com.etherware.springboot.dto.Peticiones.RutaGuardar;
import com.etherware.springboot.dto.Peticiones.RutaOrden;
import com.etherware.springboot.dto.Peticiones.ValidarPago;
import com.etherware.springboot.dto.Respuestas.DetallePedidoVista;
import com.etherware.springboot.dto.Respuestas.Mensaje;
import com.etherware.springboot.dto.Respuestas.RutaDetalle;
import com.etherware.springboot.modelo.Cliente;
import com.etherware.springboot.modelo.Pedido;
import com.etherware.springboot.modelo.Producto;
import com.etherware.springboot.modelo.Ruta;
import com.etherware.springboot.modelo.Usuario;
import com.etherware.springboot.servicio.InventarioServicio;
import com.etherware.springboot.servicio.PedidoServicio;
import com.etherware.springboot.util.Parametros;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Pedidos, validación manual de pagos, asignaciones y rutas de entrega. */
@RestController
@RequestMapping("/api/pedidos")
public class PedidoControlador {

    private final PedidoServicio pedidoServicio;
    private final InventarioServicio inventarioServicio;

    public PedidoControlador(PedidoServicio pedidoServicio,
            InventarioServicio inventarioServicio) {
        this.pedidoServicio = pedidoServicio;
        this.inventarioServicio = inventarioServicio;
    }

    @GetMapping
    @RequiereRol({1, 3, 4})
    public List<Pedido> listar(@RequestParam(required = false) String estadoPago,
            @RequestParam(required = false) String estadoEntrega,
            @RequestParam(required = false) String q) {
        return pedidoServicio.listar(estadoPago, estadoEntrega, q);
    }

    @GetMapping("/{id}")
    @RequiereRol({1, 3, 4})
    public DetallePedidoVista detalle(@PathVariable Integer id,
            @RequestAttribute("usuarioActual") Usuario actor) {
        return pedidoServicio.obtenerDetalle(Parametros.idRequerido(id, "pedido"), actor);
    }

    @PostMapping
    @RequiereRol({1, 3, 4})
    public Pedido crear(@RequestBody PedidoGuardar peticion,
            @RequestAttribute("usuarioActual") Usuario actor) {
        return pedidoServicio.crearPedido(peticion, actor);
    }

    @PostMapping("/validar-pago")
    @RequiereRol({1, 4})
    public Mensaje validarPago(@RequestBody ValidarPago peticion,
            @RequestAttribute("usuarioActual") Usuario actor) {
        if (peticion == null || peticion.idPedido() == null) {
            throw new IllegalArgumentException("El campo pedido es obligatorio.");
        }
        Parametros.idRequerido(peticion.idPedido(), "pedido");
        pedidoServicio.validarPago(peticion, actor);
        return new Mensaje("aprobar".equalsIgnoreCase(peticion.decision() == null ? "" : peticion.decision().trim())
                ? "Pago aprobado. El pedido pasó a preparación."
                : "Pago rechazado. El pedido fue cancelado.");
    }

    @PostMapping("/asignar")
    @RequiereRol({1, 3})
    public Mensaje asignar(@RequestBody Asignar peticion,
            @RequestAttribute("usuarioActual") Usuario actor) {
        if (peticion == null || peticion.idPedido() == null) {
            throw new IllegalArgumentException("El campo pedido es obligatorio.");
        }
        Parametros.idRequerido(peticion.idPedido(), "pedido");
        pedidoServicio.asignar(peticion, actor);
        return new Mensaje("Repartidor asignado correctamente.");
    }

    @GetMapping("/clientes")
    @RequiereRol({1, 3, 4})
    public List<Cliente> clientes() {
        return pedidoServicio.listarClientes();
    }

    @GetMapping("/repartidores")
    @RequiereRol({1, 3, 4})
    public List<Usuario> repartidores() {
        return pedidoServicio.listarRepartidores();
    }

    @GetMapping("/productos")
    @RequiereRol({1, 3, 4})
    public List<Producto> productos() {
        return inventarioServicio.productosActivos();
    }

    @GetMapping("/rutas")
    @RequiereRol({1, 3})
    public List<Ruta> rutas() {
        return pedidoServicio.listarRutas();
    }

    @GetMapping("/rutas/{id}")
    @RequiereRol({1, 3})
    public RutaDetalle ruta(@PathVariable Integer id) {
        return pedidoServicio.verRuta(Parametros.idRequerido(id, "ruta"));
    }

    @PostMapping("/rutas")
    @RequiereRol({1, 3})
    public Ruta crearRuta(@RequestBody RutaGuardar peticion,
            @RequestAttribute("usuarioActual") Usuario actor) {
        return pedidoServicio.crearRuta(peticion, actor);
    }

    @PostMapping("/rutas/agregar")
    @RequiereRol({1, 3})
    public Mensaje agregarEntregas(@RequestBody RutaEntregas peticion) {
        pedidoServicio.agregarEntregas(peticion);
        return new Mensaje("Entregas agregadas a la ruta correctamente.");
    }

    @PostMapping("/rutas/ordenar")
    @RequiereRol({1, 3})
    public Mensaje reordenar(@RequestBody RutaOrden peticion) {
        pedidoServicio.reordenar(peticion);
        return new Mensaje("Orden de visitas actualizado correctamente.");
    }
}
