package com.etherware.springboot.servicio;

import com.etherware.springboot.dto.Peticiones.UsuarioGuardar;
import com.etherware.springboot.modelo.Rol;
import com.etherware.springboot.modelo.Roles;
import com.etherware.springboot.modelo.Usuario;
import com.etherware.springboot.repositorio.RolRepositorio;
import com.etherware.springboot.repositorio.UsuarioRepositorio;
import com.etherware.springboot.util.HashPassword;
import com.etherware.springboot.util.Validador;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Administra usuarios, roles y reglas de seguridad de cuentas.
 */
@Service
public class UsuarioServicio {

    private final UsuarioRepositorio usuarioRepositorio;
    private final RolRepositorio rolRepositorio;

    public UsuarioServicio(UsuarioRepositorio usuarioRepositorio,
            RolRepositorio rolRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.rolRepositorio = rolRepositorio;
    }

    /** Lista todos los usuarios ordenados por identificador. */
    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarioRepositorio.findAllByOrderByIdUsuarioAsc();
    }

    /** Lista los roles disponibles del sistema. */
    @Transactional(readOnly = true)
    public List<Rol> listarRoles() {
        return rolRepositorio.findAll();
    }

    /** Crea o actualiza un usuario con validaciones de negocio. */
    @Transactional
    public Usuario guardar(UsuarioGuardar peticion, Usuario actor) {
        String nombre = Validador.nombrePersona(peticion.nombre(), "nombre");
        String email = Validador.email(peticion.email(), "correo electrónico");
        Integer idRol = Roles.validar(peticion.idRol());
        boolean editando = peticion.idUsuario() != null;
        Usuario usuario;
        if (editando) {
            usuario = usuarioRepositorio.findById(peticion.idUsuario())
                    .orElseThrow(() -> new IllegalArgumentException("El usuario solicitado no existe."));
        } else {
            usuario = new Usuario();
        }
        if (usuarioRepositorio.existsByEmailIgnoreCaseAndIdUsuarioNot(email,
                editando ? usuario.getIdUsuario() : -1)) {
            throw new IllegalArgumentException(
                    "Ya existe un usuario registrado con ese correo electrónico.");
        }
        boolean activo = peticion.activo() == null
                ? (!editando || usuario.isActivo()) : peticion.activo();
        if (editando && usuario.getIdUsuario().equals(actor.getIdUsuario())
                && (!idRol.equals(usuario.getIdRol()) || activo != usuario.isActivo())) {
            throw new IllegalArgumentException(
                    "No puedes cambiar tu propio rol ni desactivar tu cuenta.");
        }
        boolean eraAdminActivo = editando && usuario.isActivo()
                && Integer.valueOf(1).equals(usuario.getIdRol());
        if (eraAdminActivo && (!activo || !Integer.valueOf(1).equals(idRol))
                && usuarioRepositorio.countByIdRolAndActivoTrue(1) <= 1) {
            throw new IllegalArgumentException(
                    "Debe permanecer al menos un Administrador General activo.");
        }
        boolean cambiaContrasena = !editando || (peticion.password() != null
                && !peticion.password().isBlank());
        if (cambiaContrasena) {
            Validador.contrasena(peticion.password());
            usuario.setContrasenaHash(HashPassword.hashear(peticion.password()));
        }
        usuario.setNombre(nombre);
        usuario.setEmail(email);
        usuario.setIdRol(idRol);
        usuario.setActivo(activo);
        return usuarioRepositorio.save(usuario);
    }

    /** Activa o desactiva un usuario respetando las protecciones de administrador. */
    @Transactional
    public Usuario cambiarEstado(Integer idUsuario, boolean activo, Usuario actor) {
        Usuario usuario = usuarioRepositorio.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("El usuario solicitado no existe."));
        if (!activo && usuario.getIdUsuario().equals(actor.getIdUsuario())) {
            throw new IllegalArgumentException("No puedes desactivar tu propia cuenta.");
        }
        if (!activo && usuario.isActivo() && Integer.valueOf(1).equals(usuario.getIdRol())
                && usuarioRepositorio.countByIdRolAndActivoTrue(1) <= 1) {
            throw new IllegalArgumentException(
                    "Debe permanecer al menos un Administrador General activo.");
        }
        usuario.setActivo(activo);
        return usuarioRepositorio.save(usuario);
    }
}
