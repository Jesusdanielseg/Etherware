package com.etherware.springboot.controlador;

import com.etherware.springboot.dto.Peticiones.PedidoGuardar;
import com.etherware.springboot.dto.Respuestas.CatalogoVista;
import com.etherware.springboot.dto.Respuestas.ConfirmacionPedido;
import com.etherware.springboot.dto.Respuestas.Mensaje;
import com.etherware.springboot.modelo.Pedido;
import com.etherware.springboot.servicio.InventarioServicio;
import com.etherware.springboot.servicio.PedidoServicio;
import com.etherware.springboot.util.Parametros;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Catálogo público y registro de pedidos desde el carrito sin autenticación. */
@RestController
@RequestMapping("/api/public")
public class PublicoControlador {

    private final InventarioServicio inventarioServicio;
    private final PedidoServicio pedidoServicio;

    public PublicoControlador(InventarioServicio inventarioServicio,
            PedidoServicio pedidoServicio) {
        this.inventarioServicio = inventarioServicio;
        this.pedidoServicio = pedidoServicio;
    }

    @GetMapping("/catalogo")
    public CatalogoVista catalogo(@RequestParam(required = false) String q,
            @RequestParam(required = false) String categoria) {
        return inventarioServicio.catalogo(q, categoria);
    }

    @GetMapping("/config")
    public Map<String, String> configuracion() {
        return Map.of("whatsapp", com.etherware.springboot.util.ConfiguracionNegocio.telefonoWhatsApp());
    }

    @PostMapping("/pedidos")
    public Map<String, Object> crearPedido(@RequestBody PedidoGuardar peticion) {
        Pedido pedido = pedidoServicio.crearPedido(peticion, null);
        return Map.of("idPedido", pedido.getIdPedido(),
                "mensaje", "Pedido registrado. Pago pendiente de validación manual.");
    }

    @GetMapping("/pedidos/{id}")
    public ConfirmacionPedido confirmacion(@PathVariable Integer id) {
        return pedidoServicio.confirmacionPublica(Parametros.idRequerido(id, "pedido"));
    }
}
