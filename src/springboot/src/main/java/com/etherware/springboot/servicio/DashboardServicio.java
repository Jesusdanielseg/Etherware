package com.etherware.springboot.servicio;

import com.etherware.springboot.dto.Respuestas.ProductoAlerta;
import com.etherware.springboot.dto.Respuestas.ResumenDashboard;
import com.etherware.springboot.dto.Respuestas.TopProducto;
import com.etherware.springboot.modelo.DetallePedido;
import com.etherware.springboot.modelo.Entrega;
import com.etherware.springboot.modelo.Lead;
import com.etherware.springboot.modelo.Pedido;
import com.etherware.springboot.modelo.Producto;
import com.etherware.springboot.repositorio.DetallePedidoRepositorio;
import com.etherware.springboot.repositorio.EntregaRepositorio;
import com.etherware.springboot.repositorio.LeadRepositorio;
import com.etherware.springboot.repositorio.PedidoRepositorio;
import com.etherware.springboot.repositorio.ProductoRepositorio;
import com.etherware.springboot.util.Formato;
import com.etherware.springboot.util.Validador;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Calcula los indicadores del tablero administrativo a partir de las entidades
 * persistidas: ventas validadas, pedidos, ranking de productos, alertas de
 * inventario, leads y estado de las entregas.
 */
@Service
public class DashboardServicio {

    private final PedidoRepositorio pedidoRepositorio;
    private final DetallePedidoRepositorio detallePedidoRepositorio;
    private final LeadRepositorio leadRepositorio;
    private final EntregaRepositorio entregaRepositorio;
    private final ProductoRepositorio productoRepositorio;
    private final InventarioServicio inventarioServicio;

    public DashboardServicio(PedidoRepositorio pedidoRepositorio,
            DetallePedidoRepositorio detallePedidoRepositorio,
            LeadRepositorio leadRepositorio,
            EntregaRepositorio entregaRepositorio,
            ProductoRepositorio productoRepositorio,
            InventarioServicio inventarioServicio) {
        this.pedidoRepositorio = pedidoRepositorio;
        this.detallePedidoRepositorio = detallePedidoRepositorio;
        this.leadRepositorio = leadRepositorio;
        this.entregaRepositorio = entregaRepositorio;
        this.productoRepositorio = productoRepositorio;
        this.inventarioServicio = inventarioServicio;
    }

    /** Genera el resumen del tablero para el rango de fechas indicado. */
    @Transactional(readOnly = true)
    public ResumenDashboard resumen(String desdeTexto, String hastaTexto) {
        LocalDate desde = Validador.fechaOpcional(desdeTexto, "fecha inicial");
        LocalDate hasta = Validador.fechaOpcional(hastaTexto, "fecha final");
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new IllegalArgumentException(
                    "La fecha inicial no puede ser posterior a la fecha final.");
        }

        List<Pedido> pedidos = pedidoRepositorio.findAllByOrderByFechaCreacionDescIdPedidoDesc();
        BigDecimal totalVentas = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        int totalPedidos = 0;
        int pendientesPago = 0;
        int entregados = 0;
        Map<Integer, Integer> cantidades = new HashMap<>();
        Map<Integer, BigDecimal> valores = new HashMap<>();
        Map<Integer, String> nombres = new HashMap<>();
        for (Producto producto : productoRepositorio.findAll()) {
            nombres.put(producto.getIdProducto(), producto.getNombre());
        }

        for (Pedido pedido : pedidos) {
            if (!enRango(pedido.getFechaCreacion(), desde, hasta)) {
                continue;
            }
            totalPedidos++;
            if ("VALIDADO".equals(pedido.getEstadoPago())) {
                totalVentas = totalVentas.add(valorSeguro(pedido.getTotal()));
            }
            if ("PENDIENTE".equals(pedido.getEstadoPago())) {
                pendientesPago++;
            }
            if ("ENTREGADO".equals(pedido.getEstadoEntrega())) {
                entregados++;
            }
            if ("VALIDADO".equals(pedido.getEstadoPago())) {
                for (DetallePedido detalle : detallePedidoRepositorio
                        .findByIdPedidoOrderByIdDetalleAsc(pedido.getIdPedido())) {
                    int cantidad = detalle.getCantidad() == null ? 0 : detalle.getCantidad();
                    BigDecimal precio = valorSeguro(detalle.getPrecioUnitario());
                    BigDecimal subtotal = detalle.getSubtotal() != null
                            ? detalle.getSubtotal() : precio.multiply(BigDecimal.valueOf(cantidad));
                    cantidades.merge(detalle.getIdProducto(), cantidad, Integer::sum);
                    valores.merge(detalle.getIdProducto(), subtotal, BigDecimal::add);
                    if (!nombres.containsKey(detalle.getIdProducto())) {
                        nombres.put(detalle.getIdProducto(), "Producto #" + detalle.getIdProducto());
                    }
                }
            }
        }

        List<TopProducto> topProductos = new ArrayList<>();
        cantidades.entrySet().stream()
                .sorted(Comparator.<Map.Entry<Integer, Integer>>comparingInt(Map.Entry::getValue)
                        .reversed()
                        .thenComparing(e -> valores.getOrDefault(e.getKey(), BigDecimal.ZERO),
                                Comparator.reverseOrder()))
                .limit(5)
                .forEach(e -> {
                    BigDecimal valor = valores.getOrDefault(e.getKey(), BigDecimal.ZERO);
                    topProductos.add(new TopProducto(
                            nombres.getOrDefault(e.getKey(), "Producto"),
                            e.getValue(), valor, Formato.moneda(valor)));
                });

        Map<String, Integer> leadsPorEstado = new LinkedHashMap<>();
        for (String estado : new String[] {"NUEVO", "CONTACTADO", "CONVERTIDO", "DESCARTADO"}) {
            leadsPorEstado.put(estado, 0);
        }
        List<Lead> leads = leadRepositorio.findAllByOrderByFechaCreacionDescIdLeadDesc();
        for (Lead lead : leads) {
            leadsPorEstado.merge(lead.getEstado(), 1, Integer::sum);
        }

        Map<String, Integer> entregasPorEstado = new LinkedHashMap<>();
        for (String estado : new String[] {
                "ASIGNADA", "EN_CAMINO", "ENTREGADO", "FALLIDO", "REPROGRAMADO"}) {
            entregasPorEstado.put(estado, 0);
        }
        List<Entrega> entregas = entregaRepositorio.findAll();
        for (Entrega entrega : entregas) {
            if (entrega.getEstado() != null) {
                entregasPorEstado.merge(entrega.getEstado(), 1, Integer::sum);
            }
        }

        List<ProductoAlerta> alertas = inventarioServicio.listarAlertas();

        return new ResumenDashboard(
                desde == null ? null : desde.toString(),
                hasta == null ? null : hasta.toString(),
                desde == null ? "Sin límite" : Formato.fecha(desde),
                hasta == null ? "Sin límite" : Formato.fecha(hasta),
                totalVentas,
                Formato.moneda(totalVentas),
                totalPedidos,
                pendientesPago,
                entregados,
                leads.size(),
                alertas.size(),
                leadsPorEstado,
                entregasPorEstado,
                topProductos,
                alertas);
    }

    private static boolean enRango(LocalDateTime fecha, LocalDate desde, LocalDate hasta) {
        if (fecha == null) {
            return desde == null && hasta == null;
        }
        if (desde != null && fecha.isBefore(desde.atStartOfDay())) {
            return false;
        }
        return hasta == null || fecha.isBefore(hasta.plusDays(1).atStartOfDay());
    }

    private static BigDecimal valorSeguro(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }
}
