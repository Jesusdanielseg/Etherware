package com.etherware.springboot.servicio;

import com.etherware.springboot.dto.Peticiones.Login;
import com.etherware.springboot.modelo.Usuario;
import com.etherware.springboot.repositorio.UsuarioRepositorio;
import com.etherware.springboot.util.HashPassword;
import com.etherware.springboot.util.Validador;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Autentica usuarios con correo y contraseña verificada mediante PBKDF2.
 */
@Service
public class AutenticacionServicio {

    private final UsuarioRepositorio usuarioRepositorio;

    public AutenticacionServicio(UsuarioRepositorio usuarioRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
    }

    /** Valida credenciales y devuelve el usuario activo autenticado. */
    @Transactional(readOnly = true)
    public Usuario autenticar(Login peticion) {
        String email = Validador.email(peticion.email(), "correo electrónico");
        String password = Validador.requerido(peticion.password(), "contraseña", 72);
        Usuario usuario = usuarioRepositorio.findByEmailIgnoreCase(email).orElse(null);
        if (usuario == null || !HashPassword.verificar(password, usuario.getContrasenaHash())) {
            throw new IllegalArgumentException(
                    "Correo electrónico o contraseña incorrectos.");
        }
        if (!usuario.isActivo()) {
            throw new IllegalArgumentException(
                    "Tu cuenta está inactiva. Comunícate con el Administrador General.");
        }
        return usuario;
    }

    /** Ruta inicial del panel según el rol del usuario. */
    public String rutaInicio(Usuario usuario) {
        int rol = usuario.getIdRol() == null ? 0 : usuario.getIdRol();
        return switch (rol) {
            case 1 -> "/dashboard";
            case 2 -> "/inventario";
            case 3, 4 -> "/pedidos";
            case 5 -> "/repartidor";
            default -> "/catalogo";
        };
    }
}
