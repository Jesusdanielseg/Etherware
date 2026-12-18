package com.etherware.springboot.config;

import com.etherware.springboot.modelo.Usuario;
import com.etherware.springboot.repositorio.UsuarioRepositorio;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.Arrays;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Valida la sesión HTTP y el rol del usuario antes de ejecutar las operaciones
 * protegidas. La comprobación se realiza en el servidor y no depende de la interfaz.
 */
@Component
public class InterceptorSesion implements HandlerInterceptor {

    private final UsuarioRepositorio usuarioRepositorio;

    public InterceptorSesion(UsuarioRepositorio usuarioRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod metodo)) {
            return true;
        }
        RequiereRol regla = metodo.getMethodAnnotation(RequiereRol.class);
        if (regla == null) {
            regla = metodo.getBeanType().getAnnotation(RequiereRol.class);
        }
        if (regla == null) {
            return true;
        }

        HttpSession sesion = request.getSession(false);
        Object atributo = sesion == null ? null : sesion.getAttribute("usuarioActual");
        if (!(atributo instanceof Usuario usuarioSesion)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Debes iniciar sesión.");
        }

        Usuario actual = usuarioRepositorio.findById(usuarioSesion.getIdUsuario()).orElse(null);
        if (actual == null || !actual.isActivo()) {
            sesion.invalidate();
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Tu cuenta no está activa. Comunícate con el Administrador General.");
        }
        boolean permitido = Arrays.stream(regla.value()).anyMatch(rol -> rol == actual.getIdRol());
        if (!permitido) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Tu rol no tiene permisos para realizar esta acción.");
        }
        request.setAttribute("usuarioActual", actual);
        return true;
    }
}
