package com.etherware.springboot.dto;

import com.etherware.springboot.modelo.DetallePedido;
import com.etherware.springboot.modelo.Entrega;
import com.etherware.springboot.modelo.Pago;
import com.etherware.springboot.modelo.Pedido;
import com.etherware.springboot.modelo.Producto;
import com.etherware.springboot.modelo.Ruta;
import com.etherware.springboot.modelo.Usuario;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Respuestas de la API REST del módulo Spring Boot.
 */
public final class Respuestas {

    private Respuestas() {
    }

    /** Respuesta genérica para operaciones exitosas. */
    public record Mensaje(String mensaje) {
    }

    /** Datos de la sesión autenticada. */
    public record SesionResponse(Usuario usuario, String rutaInicio) {
    }

    /** Enlace de WhatsApp generado para un lead. */
    public record ContactoResponse(String url) {
    }

    /** Fila del reporte consolidado de inventario. */
    public record FilaReporte(String tipo, String nombre, String categoria, String unidad,
            int stockActual, int stockMinimo, BigDecimal valorUnitario, BigDecimal valorTotal,
            boolean alerta, String valorUnitarioTexto, String valorTotalTexto) {
    }

    /** Reporte consolidado con metadatos y filas. */
    public record ReporteInventario(String fechaGeneracion, String fechaGeneracionTexto,
            String categoria, String desde, String hasta, String desdeTexto, String hastaTexto,
            List<FilaReporte> filas, int totalAlertas, BigDecimal valorTotal,
            String valorTotalTexto) {
    }

    /** Confirmación de un pre-pedido del catálogo público. */
    public record ConfirmacionPedido(Pedido pedido, List<DetallePedido> detalles, Pago pago,
            String telefonoNegocio) {
    }

    /** Vista completa de un pedido para el panel interno. */
    public record DetallePedidoVista(Pedido pedido, List<DetallePedido> detalles, Pago pago,
            Entrega entrega, List<Usuario> repartidores, boolean puedeValidarPago,
            boolean puedeAsignar) {
    }

    /** Detalle de una ruta con entregas ordenadas y disponibles. */
    public record RutaDetalle(Ruta ruta, List<Entrega> entregasRuta,
            List<Entrega> entregasDisponibles) {
    }

    /** Producto o insumo con stock en nivel de alerta. */
    public record ProductoAlerta(String tipo, String nombre, int stockActual, int stockMinimo) {
    }

    /** Producto más vendido en el periodo consultado. */
    public record TopProducto(String nombre, int cantidad, BigDecimal valor, String valorTexto) {
    }

    /** Indicadores consolidados del dashboard. */
    public record ResumenDashboard(String desde, String hasta, String desdeTexto, String hastaTexto,
            BigDecimal totalVentas, String totalVentasTexto, int totalPedidos,
            int pedidosPendientesPago, int pedidosEntregados, int totalLeads,
            int totalAlertasInventario, Map<String, Integer> leadsPorEstado,
            Map<String, Integer> entregasPorEstado, List<TopProducto> topProductos,
            List<ProductoAlerta> alertasInventario) {
    }

    /** Catálogo público con categorías disponibles y teléfono de contacto. */
    public record CatalogoVista(List<Producto> productos, List<String> categorias,
            String whatsapp) {
    }
}
