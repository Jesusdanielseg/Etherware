package com.etherware.springboot.controlador;

import com.etherware.springboot.dto.Peticiones.Login;
import com.etherware.springboot.dto.Respuestas.Mensaje;
import com.etherware.springboot.dto.Respuestas.SesionResponse;
import com.etherware.springboot.modelo.Usuario;
import com.etherware.springboot.repositorio.UsuarioRepositorio;
import com.etherware.springboot.servicio.AutenticacionServicio;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Inicio y cierre de sesión mediante sesión HTTP y control de cuenta activa. */
@RestController
@RequestMapping("/api/auth")
public class AuthControlador {

    private final AutenticacionServicio autenticacionServicio;
    private final UsuarioRepositorio usuarioRepositorio;

    public AuthControlador(AutenticacionServicio autenticacionServicio,
            UsuarioRepositorio usuarioRepositorio) {
        this.autenticacionServicio = autenticacionServicio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    @PostMapping("/login")
    public SesionResponse login(@Valid @RequestBody Login peticion, HttpServletRequest request) {
        Usuario usuario = autenticacionServicio.autenticar(peticion);
        HttpSession sesion = request.getSession(true);
        sesion.setAttribute("usuarioActual", usuario);
        return new SesionResponse(usuario, autenticacionServicio.rutaInicio(usuario));
    }

    @PostMapping("/logout")
    public Mensaje logout(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
        return new Mensaje("Sesión cerrada correctamente.");
    }

    @GetMapping("/sesion")
    public ResponseEntity<?> sesion(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion == null || !(sesion.getAttribute("usuarioActual") instanceof Usuario usuario)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new Mensaje("No hay una sesión activa."));
        }
        Usuario actual = usuarioRepositorio.findById(usuario.getIdUsuario())
                .filter(Usuario::isActivo).orElse(null);
        if (actual == null) {
            sesion.invalidate();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new Mensaje("La sesión ya no es válida."));
        }
        return ResponseEntity.ok(new SesionResponse(actual, autenticacionServicio.rutaInicio(actual)));
    }
}
