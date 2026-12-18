package com.etherware.catalogo.util;

import com.etherware.catalogo.modelo.ItemCarrito;
import com.etherware.inventario.dao.ProductoDAO;
import com.etherware.inventario.modelo.Producto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Mantiene el carrito de compras en sesión como un mapa idProducto -> cantidad.
 */
public final class CarritoUtil {

    public static final String ATRIBUTO_CARRITO = "carritoCompras";

    private CarritoUtil() {
        // Clase utilitaria.
    }

    /**
     * Obtiene el carrito de la sesión actual, creándolo si aún no existe.
     */
    @SuppressWarnings("unchecked")
    public static Map<Integer, Integer> obtenerCarrito(HttpServletRequest request) {
        HttpSession sesion = request.getSession(true);
        Object valor = sesion.getAttribute(ATRIBUTO_CARRITO);
        if (valor instanceof Map<?, ?>) {
            return (Map<Integer, Integer>) valor;
        }
        Map<Integer, Integer> carrito = new LinkedHashMap<>();
        sesion.setAttribute(ATRIBUTO_CARRITO, carrito);
        return carrito;
    }

    /**
     * Carga los productos del carrito desde la base de datos para mostrar sus precios vigentes.
     */
    public static List<ItemCarrito> cargarItems(
            Map<Integer, Integer> carrito, ProductoDAO productoDAO) {
        List<ItemCarrito> items = new ArrayList<>();
        for (Map.Entry<Integer, Integer> entrada : carrito.entrySet()) {
            Producto producto = productoDAO.buscarPorId(entrada.getKey());
            if (producto != null) {
                items.add(new ItemCarrito(producto, entrada.getValue()));
            }
        }
        return items;
    }

    /**
     * Calcula el total a pagar del carrito.
     */
    public static BigDecimal calcularTotal(List<ItemCarrito> items) {
        BigDecimal total = BigDecimal.ZERO;
        for (ItemCarrito item : items) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    /**
     * Cuenta el número total de unidades en el carrito.
     */
    public static int contarUnidades(Map<Integer, Integer> carrito) {
        int total = 0;
        for (Integer cantidad : carrito.values()) {
            total += cantidad == null ? 0 : cantidad;
        }
        return total;
    }
}
