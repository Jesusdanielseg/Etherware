package com.etherware.seguridad.util;

import com.etherware.comun.util.HashPassword;
import com.etherware.comun.util.Validador;
import com.etherware.seguridad.dao.UsuarioDAO;
import com.etherware.seguridad.modelo.RolSistema;
import com.etherware.seguridad.modelo.Usuario;

/**
 * Utilidad de línea de comandos para crear el primer Administrador General cuando la
 * base de datos aún no tiene usuarios. Lee los datos desde variables de entorno para
 * no escribir contraseñas en el código ni en el historial de comandos.
 */
public final class CrearAdministrador {

    private CrearAdministrador() {
        // Clase utilitaria con punto de entrada.
    }

    public static void main(String[] args) {
        String email = System.getenv("ETHERWARE_ADMIN_EMAIL");
        String contrasena = System.getenv("ETHERWARE_ADMIN_PASSWORD");
        String nombre = System.getenv("ETHERWARE_ADMIN_NOMBRE");
        if (nombre == null || nombre.isBlank()) {
            nombre = "Administrador General";
        }
        try {
            String correoValido = Validador.email(email, "correo");
            String nombreValido = Validador.nombrePersona(nombre, "nombre");
            Validador.contrasena(contrasena);
            UsuarioDAO dao = new UsuarioDAO();
            if (dao.buscarPorEmail(correoValido) != null) {
                System.out.println("Ya existe un usuario con ese correo.");
                return;
            }
            Usuario usuario = new Usuario();
            usuario.setIdRol(RolSistema.ADMINISTRADOR.getIdRol());
            usuario.setNombre(nombreValido);
            usuario.setEmail(correoValido);
            usuario.setActivo(true);
            int id = dao.insertar(usuario, HashPassword.hashear(contrasena));
            System.out.println("Administrador creado con id " + id + ".");
        } catch (IllegalArgumentException ex) {
            System.err.println("Error de validación: " + ex.getMessage());
            System.exit(1);
        } catch (RuntimeException ex) {
            System.err.println("No se pudo crear el administrador: " + ex.getMessage());
            System.exit(1);
        }
    }
}
