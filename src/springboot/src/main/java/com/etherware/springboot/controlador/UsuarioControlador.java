package com.etherware.springboot.controlador;

import com.etherware.springboot.config.RequiereRol;
import com.etherware.springboot.dto.Peticiones.EstadoPeticion;
import com.etherware.springboot.dto.Peticiones.UsuarioGuardar;
import com.etherware.springboot.dto.Respuestas.Mensaje;
import com.etherware.springboot.modelo.Rol;
import com.etherware.springboot.modelo.Usuario;
import com.etherware.springboot.servicio.UsuarioServicio;
import com.etherware.springboot.util.Parametros;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Administración de usuarios y roles; exclusiva del Administrador General. */
@RestController
@RequestMapping("/api/usuarios")
@RequiereRol(1)
public class UsuarioControlador {

    private final UsuarioServicio usuarioServicio;

    public UsuarioControlador(UsuarioServicio usuarioServicio) {
        this.usuarioServicio = usuarioServicio;
    }

    @GetMapping
    public List<Usuario> listar() {
        return usuarioServicio.listar();
    }

    @GetMapping("/roles")
    public List<Rol> roles() {
        return usuarioServicio.listarRoles();
    }

    @PostMapping
    public Usuario guardar(@RequestBody UsuarioGuardar peticion,
            @RequestAttribute("usuarioActual") Usuario actor) {
        return usuarioServicio.guardar(peticion, actor);
    }

    @PutMapping("/{id}")
    public Usuario actualizar(@PathVariable Integer id,
            @RequestBody UsuarioGuardar peticion,
            @RequestAttribute("usuarioActual") Usuario actor) {
        int idUsuario = Parametros.idRequerido(id, "usuario");
        return usuarioServicio.guardar(new UsuarioGuardar(idUsuario, peticion.idRol(),
                peticion.nombre(), peticion.email(), peticion.password(), peticion.activo()), actor);
    }

    @PostMapping("/{id}/estado")
    public Usuario estado(@PathVariable Integer id,
            @RequestBody EstadoPeticion peticion,
            @RequestAttribute("usuarioActual") Usuario actor) {
        if (peticion == null || peticion.activo() == null) {
            throw new IllegalArgumentException("El estado activo es obligatorio.");
        }
        return usuarioServicio.cambiarEstado(Parametros.idRequerido(id, "usuario"),
                peticion.activo(), actor);
    }
}
