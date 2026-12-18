package com.etherware.springboot.controlador;

import com.etherware.springboot.config.RequiereRol;
import com.etherware.springboot.dto.Peticiones.ConfirmarEntrega;
import com.etherware.springboot.dto.Peticiones.IniciarEntrega;
import com.etherware.springboot.dto.Peticiones.NovedadEntrega;
import com.etherware.springboot.dto.Respuestas.Mensaje;
import com.etherware.springboot.modelo.Entrega;
import com.etherware.springboot.modelo.Usuario;
import com.etherware.springboot.servicio.PedidoServicio;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Panel del repartidor: consulta y actualización de sus propias entregas. */
@RestController
@RequestMapping("/api/repartidor/entregas")
@RequiereRol(5)
public class RepartidorControlador {

    private final PedidoServicio pedidoServicio;

    public RepartidorControlador(PedidoServicio pedidoServicio) {
        this.pedidoServicio = pedidoServicio;
    }

    @GetMapping
    public List<Entrega> listar(@RequestAttribute("usuarioActual") Usuario actor) {
        return pedidoServicio.listarEntregasRepartidor(actor);
    }

    @PostMapping("/iniciar")
    public Mensaje iniciar(@RequestBody IniciarEntrega peticion,
            @RequestAttribute("usuarioActual") Usuario actor) {
        pedidoServicio.iniciarEntrega(peticion, actor);
        return new Mensaje("Entrega marcada como en camino.");
    }

    @PostMapping("/confirmar")
    public Mensaje confirmar(@RequestBody ConfirmarEntrega peticion,
            @RequestAttribute("usuarioActual") Usuario actor) {
        pedidoServicio.confirmarEntrega(peticion, actor);
        return new Mensaje("Entrega confirmada correctamente.");
    }

    @PostMapping("/novedad")
    public Mensaje novedad(@RequestBody NovedadEntrega peticion,
            @RequestAttribute("usuarioActual") Usuario actor) {
        pedidoServicio.reportarNovedad(peticion, actor);
        return new Mensaje("Novedad registrada correctamente.");
    }
}
