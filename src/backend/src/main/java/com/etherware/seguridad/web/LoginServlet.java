package com.etherware.seguridad.web;

import com.etherware.comun.util.HashPassword;
import com.etherware.comun.util.SesionUtil;
import com.etherware.comun.util.Validador;
import com.etherware.seguridad.dao.UsuarioDAO;
import com.etherware.seguridad.modelo.Usuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Autentica usuarios internos mediante correo y contraseña y crea la sesión HTTP.
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Usuario actual = SesionUtil.obtenerUsuario(request);
        if (actual != null && actual.isActivo()) {
            response.sendRedirect(request.getContextPath() + SesionUtil.rutaInicio(actual));
            return;
        }
        if ("1".equals(request.getParameter("cerrado"))) {
            request.setAttribute("mensaje", "Sesión cerrada correctamente.");
        }
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        request.setAttribute("email", email);
        try {
            String emailNormalizado = Validador.email(email, "correo electrónico");
            if (password == null || password.isEmpty() || password.length() > 72) {
                throw new IllegalArgumentException("La contraseña es obligatoria.");
            }
            Usuario usuario = usuarioDAO.buscarPorEmail(emailNormalizado);
            if (usuario == null || !HashPassword.verificar(password, usuario.getContrasenaHash())) {
                request.setAttribute("error", "Correo electrónico o contraseña incorrectos.");
                request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
                return;
            }
            if (!usuario.isActivo()) {
                request.setAttribute("error",
                        "Tu usuario está inactivo. Comunícate con el Administrador General.");
                request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
                return;
            }
            SesionUtil.guardarUsuario(request, usuario);
            response.sendRedirect(request.getContextPath() + SesionUtil.rutaInicio(usuario));
        } catch (IllegalArgumentException ex) {
            request.setAttribute("error", ex.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
        } catch (RuntimeException ex) {
            getServletContext().log("Error al iniciar sesión", ex);
            request.setAttribute("error", "No fue posible iniciar sesión. Intenta nuevamente.");
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
        }
    }
}
