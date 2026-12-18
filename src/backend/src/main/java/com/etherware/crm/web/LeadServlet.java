package com.etherware.crm.web;

import com.etherware.comun.util.EnlaceWhatsApp;
import com.etherware.comun.util.SesionUtil;
import com.etherware.comun.util.Validador;
import com.etherware.comun.web.Flash;
import com.etherware.crm.dao.LeadDAO;
import com.etherware.crm.modelo.Lead;
import com.etherware.seguridad.modelo.RolSistema;
import com.etherware.seguridad.modelo.Usuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Gestiona el CRUD de leads y el seguimiento mediante mensajes de WhatsApp.
 */
@WebServlet("/crm/*")
public class LeadServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final LeadDAO leadDAO = new LeadDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!SesionUtil.autorizado(request, response,
                RolSistema.ADMINISTRADOR, RolSistema.VENDEDOR)) {
            return;
        }
        String ruta = request.getPathInfo() == null ? "/" : request.getPathInfo();
        try {
            if ("/nuevo".equals(ruta) || "/editar".equals(ruta)) {
                Lead leadEditar = null;
                if ("/editar".equals(ruta)) {
                    Integer id = Validador.enteroOpcional(request.getParameter("id"));
                    if (id == null) {
                        throw new IllegalArgumentException("Selecciona un lead válido.");
                    }
                    leadEditar = leadDAO.buscarPorId(id);
                    if (leadEditar == null) {
                        throw new IllegalArgumentException("El lead solicitado no existe.");
                    }
                }
                request.setAttribute("leadEditar", leadEditar);
                request.getRequestDispatcher("/WEB-INF/views/crm/formulario.jsp")
                        .forward(request, response);
                return;
            }
            String busqueda = request.getParameter("q");
            String zona = request.getParameter("zona");
            String temperatura = request.getParameter("temperatura");
            String estado = request.getParameter("estado");
            request.setAttribute("leads", leadDAO.listar(busqueda, zona, temperatura, estado));
            request.setAttribute("q", busqueda);
            request.setAttribute("zonaSeleccionada", zona);
            request.setAttribute("temperaturaSeleccionada", temperatura);
            request.setAttribute("estadoSeleccionado", estado);
            request.getRequestDispatcher("/WEB-INF/views/crm/lista.jsp")
                    .forward(request, response);
        } catch (IllegalArgumentException ex) {
            Flash.error(request, ex.getMessage());
            response.sendRedirect(request.getContextPath() + "/crm");
        } catch (RuntimeException ex) {
            getServletContext().log("Error al consultar leads", ex);
            Flash.error(request, "No fue posible consultar los leads.");
            response.sendRedirect(request.getContextPath() + "/crm");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        if (!SesionUtil.autorizado(request, response,
                RolSistema.ADMINISTRADOR, RolSistema.VENDEDOR)) {
            return;
        }
        String ruta = request.getPathInfo() == null ? "/" : request.getPathInfo();
        try {
            if ("/guardar".equals(ruta)) {
                guardar(request);
                response.sendRedirect(request.getContextPath() + "/crm");
                return;
            }
            if ("/eliminar".equals(ruta)) {
                int id = Validador.enteroPositivo(request.getParameter("idLead"), "lead");
                if (!leadDAO.eliminar(id)) {
                    throw new IllegalArgumentException("El lead ya no existe.");
                }
                Flash.exito(request, "Lead eliminado correctamente.");
                response.sendRedirect(request.getContextPath() + "/crm");
                return;
            }
            if ("/contactar".equals(ruta)) {
                contactar(request, response);
                return;
            }
            throw new IllegalArgumentException("Acción no válida.");
        } catch (IllegalArgumentException ex) {
            Flash.error(request, ex.getMessage());
            response.sendRedirect(request.getContextPath()
                    + ("/guardar".equals(ruta) ? "/crm" : "/crm"));
        } catch (RuntimeException ex) {
            getServletContext().log("Error al procesar lead", ex);
            Flash.error(request, "No fue posible completar la operación sobre el lead.");
            response.sendRedirect(request.getContextPath() + "/crm");
        }
    }

    private void guardar(HttpServletRequest request) {
        Integer id = Validador.enteroOpcional(request.getParameter("idLead"));
        Lead lead = id == null ? new Lead() : leadDAO.buscarPorId(id);
        if (lead == null) {
            throw new IllegalArgumentException("El lead solicitado no existe.");
        }
        Usuario usuario = SesionUtil.obtenerUsuario(request);
        lead.setNombre(Validador.nombrePersona(request.getParameter("nombre"), "nombre"));
        lead.setTelefono(Validador.telefono(request.getParameter("telefono"), "teléfono"));
        lead.setOrigen(Validador.requerido(request.getParameter("origen"), "origen", 30));
        lead.setZona(Validador.opcionOpcional(
                request.getParameter("zona"), "zona", "NORTE", "CENTRO", "SUR"));
        lead.setTemperatura(Validador.opcionOpcional(request.getParameter("temperatura"),
                "temperatura", "FRIO", "TIBIO", "CALIENTE"));
        String estado = request.getParameter("estado");
        lead.setEstado(Validador.opcion(
                estado == null || estado.isBlank() ? "NUEVO" : estado, "estado",
                "NUEVO", "CONTACTADO", "CONVERTIDO", "DESCARTADO"));
        lead.setIdUsuarioActualizacion(usuario.getIdUsuario());
        if (id == null) {
            lead.setIdUsuario(usuario.getIdUsuario());
            leadDAO.insertar(lead);
            Flash.exito(request, "Lead registrado correctamente.");
        } else {
            leadDAO.actualizar(lead);
            Flash.exito(request, "Lead actualizado correctamente.");
        }
    }

    private void contactar(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        int idLead = Validador.enteroPositivo(request.getParameter("idLead"), "lead");
        Lead lead = leadDAO.buscarPorId(idLead);
        if (lead == null) {
            throw new IllegalArgumentException("El lead solicitado no existe.");
        }
        String mensaje = Validador.requerido(
                request.getParameter("mensaje"), "mensaje de WhatsApp", 1000);
        leadDAO.actualizarContacto(idLead, SesionUtil.obtenerUsuario(request).getIdUsuario());
        String enlace = EnlaceWhatsApp.construir(lead.getTelefono(), mensaje);
        response.sendRedirect(enlace);
    }
}
