package com.etherware.catalogo.web;

import com.etherware.inventario.dao.ProductoDAO;
import com.etherware.inventario.modelo.Producto;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Catálogo público de productos activos con búsqueda y filtro por categoría.
 */
@WebServlet("/catalogo")
public class CatalogoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final ProductoDAO productoDAO = new ProductoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String busqueda = request.getParameter("q");
        String categoria = request.getParameter("categoria");
        request.setAttribute("productos", productoDAO.listarCatalogo(busqueda, categoria));
        request.setAttribute("categorias", productoDAO.listarCategorias());
        request.setAttribute("q", busqueda);
        request.setAttribute("categoriaSeleccionada", categoria);
        request.getRequestDispatcher("/WEB-INF/views/catalogo.jsp").forward(request, response);
    }
}
