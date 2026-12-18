package com.etherware.seguridad.web;

import com.etherware.comun.util.HashPassword;
import com.etherware.comun.util.SesionUtil;
import com.etherware.comun.util.Validador;
import com.etherware.comun.web.Flash;
import com.etherware.seguridad.dao.UsuarioDAO;
import com.etherware.seguridad.modelo.RolSistema;
import com.etherware.seguridad.modelo.Usuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Administración de usuarios internos y asignación de roles. Solo el Administrador General.
 */
@WebServlet("/usuarios/*")
public class UsuarioServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!SesionUtil.autorizado(request, response, RolSistema.ADMINISTRADOR)) {
            return;
        }
        String ruta = request.getPathInfo() == null ? "/" : request.getPathInfo();
        try {
            if ("/nuevo".equals(ruta) || "/editar".equals(ruta)) {
                Usuario usuarioEditar = null;
                if ("/editar".equals(ruta)) {
                    Integer id = Validador.enteroOpcional(request.getParameter("id"));
                    if (id == null) {
                        throw new IllegalArgumentException("Selecciona un usuario válido.");
                    }
                    usuarioEditar = usuarioDAO.buscarPorId(id);
                    if (usuarioEditar == null) {
                        throw new IllegalArgumentException("El usuario solicitado no existe.");
                    }
                }
                request.setAttribute("usuarioEditar", usuarioEditar);
                request.setAttribute("roles", RolSistema.values());
                request.getRequestDispatcher("/WEB-INF/views/usuarios/formulario.jsp")
                        .forward(request, response);
                return;
            }
            request.setAttribute("usuarios", usuarioDAO.listar());
            request.getRequestDispatcher("/WEB-INF/views/usuarios/lista.jsp")
                    .forward(request, response);
        } catch (IllegalArgumentException ex) {
            Flash.error(request, ex.getMessage());
            response.sendRedirect(request.getContextPath() + "/usuarios");
        } catch (RuntimeException ex) {
            getServletContext().log("Error al consultar usuarios", ex);
            Flash.error(request, "No fue posible consultar los usuarios.");
            response.sendRedirect(request.getContextPath() + "/usuarios");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        if (!SesionUtil.autorizado(request, response, RolSistema.ADMINISTRADOR)) {
            return;
        }
        String ruta = request.getPathInfo() == null ? "/" : request.getPathInfo();
        try {
            if ("/estado".equals(ruta)) {
                cambiarEstado(request);
            } else if ("/guardar".equals(ruta)) {
                guardar(request);
            } else {
                throw new IllegalArgumentException("Acción no válida.");
            }
            response.sendRedirect(request.getContextPath() + "/usuarios");
        } catch (IllegalArgumentException ex) {
            Flash.error(request, ex.getMessage());
            response.sendRedirect(request.getContextPath()
                    + ("/nuevo".equals(ruta) ? "/usuarios/nuevo" : "/usuarios"));
        } catch (RuntimeException ex) {
            getServletContext().log("Error al guardar usuario", ex);
            Flash.error(request, "No fue posible guardar la información del usuario.");
            response.sendRedirect(request.getContextPath() + "/usuarios");
        }
    }

    private void guardar(HttpServletRequest request) {
        Integer id = Validador.enteroOpcional(request.getParameter("idUsuario"));
        Usuario usuario = id == null ? new Usuario() : usuarioDAO.buscarPorId(id);
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario solicitado no existe.");
        }
        int idRol = Validador.enteroPositivo(request.getParameter("idRol"), "rol");
        RolSistema rol = RolSistema.desdeId(idRol);
        String nombre = Validador.nombrePersona(request.getParameter("nombre"), "nombre");
        String email = Validador.email(request.getParameter("email"), "correo electrónico");
        boolean activo = "1".equals(request.getParameter("activo"));
        String contrasena = request.getParameter("password");
        String nuevoHash = null;
        if (id == null || (contrasena != null && !contrasena.isEmpty())) {
            nuevoHash = HashPassword.hashear(Validador.contrasena(contrasena));
        }

        Usuario sesion = SesionUtil.obtenerUsuario(request);
        if (id != null && id == sesion.getIdUsuario()
                && (rol != RolSistema.ADMINISTRADOR || !activo)) {
            throw new IllegalArgumentException(
                    "No puedes desactivar tu propia cuenta ni cambiar tu rol de Administrador.");
        }
        if (id != null && usuario.isActivo() && usuario.getIdRol() == RolSistema.ADMINISTRADOR.getIdRol()
                && (rol != RolSistema.ADMINISTRADOR || !activo)
                && esUltimoAdministradorActivo(usuario.getIdUsuario())) {
            throw new IllegalArgumentException(
                    "Debe existir al menos un Administrador General activo en el sistema.");
        }

        usuario.setIdRol(rol.getIdRol());
        usuario.setNombre(nombre);
        usuario.setEmail(email);
        usuario.setActivo(activo);
        if (id == null) {
            usuarioDAO.insertar(usuario, nuevoHash);
            Flash.exito(request, "Usuario registrado correctamente.");
        } else {
            usuarioDAO.actualizar(usuario, nuevoHash);
            Flash.exito(request, "Usuario actualizado correctamente.");
        }
    }

    private void cambiarEstado(HttpServletRequest request) {
        int id = Validador.enteroPositivo(request.getParameter("idUsuario"), "usuario");
        boolean activo = "1".equals(request.getParameter("activo"));
        Usuario usuario = usuarioDAO.buscarPorId(id);
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario solicitado no existe.");
        }
        Usuario sesion = SesionUtil.obtenerUsuario(request);
        if (id == sesion.getIdUsuario() && !activo) {
            throw new IllegalArgumentException("No puedes desactivar tu propia cuenta.");
        }
        if (!activo && usuario.isActivo()
                && usuario.getIdRol() == RolSistema.ADMINISTRADOR.getIdRol()
                && esUltimoAdministradorActivo(id)) {
            throw new IllegalArgumentException(
                    "Debe existir al menos un Administrador General activo en el sistema.");
        }
        usuarioDAO.cambiarActivo(id, activo);
        Flash.exito(request, activo ? "Usuario activado correctamente."
                : "Usuario desactivado correctamente.");
    }

    private boolean esUltimoAdministradorActivo(int idExcluido) {
        List<Usuario> usuarios = usuarioDAO.listar();
        int activos = 0;
        for (Usuario usuario : usuarios) {
            if (usuario.getIdUsuario() != idExcluido && usuario.isActivo()
                    && usuario.getIdRol() == RolSistema.ADMINISTRADOR.getIdRol()) {
                activos++;
            }
        }
        return activos == 0;
    }
}
