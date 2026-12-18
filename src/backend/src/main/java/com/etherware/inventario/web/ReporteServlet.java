package com.etherware.inventario.web;

import com.etherware.comun.util.ExportadorXlsx;
import com.etherware.comun.util.Formato;
import com.etherware.comun.util.SesionUtil;
import com.etherware.comun.util.Validador;
import com.etherware.comun.web.Flash;
import com.etherware.inventario.dao.ReporteInventarioDAO;
import com.etherware.inventario.modelo.FilaReporteInventario;
import com.etherware.inventario.modelo.ReporteInventario;
import com.etherware.inventario.util.ReporteInventarioPdf;
import com.etherware.seguridad.modelo.RolSistema;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Muestra el reporte de inventario y permite descargarlo en PDF o Excel.
 */
@WebServlet("/inventario/reporte")
public class ReporteServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final ReporteInventarioDAO reporteDAO = new ReporteInventarioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!SesionUtil.autorizado(request, response,
                RolSistema.ADMINISTRADOR, RolSistema.BODEGA)) {
            return;
        }
        String formato = request.getParameter("formato");
        String categoria = request.getParameter("categoria");
        String desdeTexto = request.getParameter("desde");
        String hastaTexto = request.getParameter("hasta");
        try {
            LocalDate desde = Validador.fechaOpcional(desdeTexto, "fecha inicial");
            LocalDate hasta = Validador.fechaOpcional(hastaTexto, "fecha final");
            ReporteInventario reporte = reporteDAO.generar(categoria, desde, hasta);
            if ("pdf".equalsIgnoreCase(formato)) {
                byte[] pdf = ReporteInventarioPdf.generar(reporte);
                enviarArchivo(response, "application/pdf", "reporte_inventario.pdf", pdf);
                return;
            }
            if ("xlsx".equalsIgnoreCase(formato)) {
                byte[] xlsx = generarExcel(reporte);
                enviarArchivo(response,
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                        "reporte_inventario.xlsx", xlsx);
                return;
            }
            request.setAttribute("reporte", reporte);
            request.setAttribute("categorias", reporteDAO.listarCategorias());
            request.setAttribute("categoriaSeleccionada", categoria);
            request.setAttribute("desde", desdeTexto);
            request.setAttribute("hasta", hastaTexto);
            request.getRequestDispatcher("/WEB-INF/views/inventario/reporte.jsp")
                    .forward(request, response);
        } catch (IllegalArgumentException ex) {
            if (formato != null && !formato.isBlank()) {
                response.reset();
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.setContentType("text/plain; charset=UTF-8");
                response.getWriter().write(ex.getMessage());
            } else {
                Flash.error(request, ex.getMessage());
                response.sendRedirect(request.getContextPath() + "/inventario/reporte");
            }
        } catch (RuntimeException ex) {
            getServletContext().log("Error al generar reporte de inventario", ex);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "No fue posible generar el reporte.");
        }
    }

    private byte[] generarExcel(ReporteInventario reporte) {
        List<String> encabezados = Arrays.asList(
                "Tipo", "Nombre", "Categoría", "Unidad", "Stock actual", "Stock mínimo",
                "Valor unitario", "Valor total", "Alerta");
        List<List<String>> filas = new ArrayList<>();
        for (FilaReporteInventario fila : reporte.getFilas()) {
            filas.add(Arrays.asList(
                    fila.getTipo(),
                    fila.getNombre(),
                    fila.getCategoria(),
                    fila.getUnidad(),
                    String.valueOf(fila.getStockActual()),
                    String.valueOf(fila.getStockMinimo()),
                    Formato.moneda(fila.getValorUnitario()),
                    Formato.moneda(fila.getValorTotal()),
                    fila.isAlerta() ? "STOCK BAJO" : "OK"));
        }
        filas.add(Arrays.asList("", "", "", "", "", "",
                "Total estimado", Formato.moneda(reporte.getValorTotal()),
                reporte.getTotalAlertas() + " alertas"));
        return ExportadorXlsx.generar("Inventario", encabezados, filas);
    }

    private void enviarArchivo(HttpServletResponse response, String tipoContenido,
            String nombreArchivo, byte[] contenido) throws IOException {
        String fecha = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String nombre = nombreArchivo.replace(".", "_" + fecha + ".");
        response.setContentType(tipoContenido);
        response.setHeader("Content-Disposition", "attachment; filename=\"" + nombre + "\"");
        response.setContentLength(contenido.length);
        response.getOutputStream().write(contenido);
    }
}
