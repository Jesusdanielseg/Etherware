package com.etherware.dashboard.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Indicadores consolidados del tablero administrativo.
 */
public class ResumenDashboard {

    private LocalDateTime fechaGeneracion;
    private String desdeTexto;
    private String hastaTexto;
    private BigDecimal totalVentas = BigDecimal.ZERO;
    private int totalPedidos;
    private int pedidosPendientesPago;
    private int pedidosEntregados;
    private int totalLeads;
    private int totalAlertasInventario;
    private final List<ProductoVendido> topProductos = new ArrayList<>();
    private final List<AlertaStock> alertasInventario = new ArrayList<>();
    private final Map<String, Integer> leadsPorEstado = new LinkedHashMap<>();
    private final Map<String, Integer> entregasPorEstado = new LinkedHashMap<>();

    public LocalDateTime getFechaGeneracion() {
        return fechaGeneracion;
    }

    public void setFechaGeneracion(LocalDateTime fechaGeneracion) {
        this.fechaGeneracion = fechaGeneracion;
    }

    public String getDesdeTexto() {
        return desdeTexto;
    }

    public void setDesdeTexto(String desdeTexto) {
        this.desdeTexto = desdeTexto;
    }

    public String getHastaTexto() {
        return hastaTexto;
    }

    public void setHastaTexto(String hastaTexto) {
        this.hastaTexto = hastaTexto;
    }

    public BigDecimal getTotalVentas() {
        return totalVentas;
    }

    /**
     * Total de ventas formateado para mostrar en pantalla.
     */
    public String getTotalVentasTexto() {
        return com.etherware.comun.util.Formato.moneda(totalVentas);
    }

    /**
     * Fecha de generación formateada para mostrar en pantalla.
     */
    public String getFechaGeneracionTexto() {
        return com.etherware.comun.util.Formato.fechaHora(fechaGeneracion);
    }

    public void setTotalVentas(BigDecimal totalVentas) {
        this.totalVentas = totalVentas;
    }

    public int getTotalPedidos() {
        return totalPedidos;
    }

    public void setTotalPedidos(int totalPedidos) {
        this.totalPedidos = totalPedidos;
    }

    public int getPedidosPendientesPago() {
        return pedidosPendientesPago;
    }

    public void setPedidosPendientesPago(int pedidosPendientesPago) {
        this.pedidosPendientesPago = pedidosPendientesPago;
    }

    public int getPedidosEntregados() {
        return pedidosEntregados;
    }

    public void setPedidosEntregados(int pedidosEntregados) {
        this.pedidosEntregados = pedidosEntregados;
    }

    public int getTotalLeads() {
        return totalLeads;
    }

    public void setTotalLeads(int totalLeads) {
        this.totalLeads = totalLeads;
    }

    public int getTotalAlertasInventario() {
        return totalAlertasInventario;
    }

    public void setTotalAlertasInventario(int totalAlertasInventario) {
        this.totalAlertasInventario = totalAlertasInventario;
    }

    public List<ProductoVendido> getTopProductos() {
        return topProductos;
    }

    public List<AlertaStock> getAlertasInventario() {
        return alertasInventario;
    }

    public Map<String, Integer> getLeadsPorEstado() {
        return leadsPorEstado;
    }

    public Map<String, Integer> getEntregasPorEstado() {
        return entregasPorEstado;
    }

    /**
     * Producto con su cantidad y valor vendido en el periodo consultado.
     */
    public static class ProductoVendido {

        private String nombre;
        private int cantidad;
        private BigDecimal valor;

        public String getNombre() {
            return nombre;
        }

        public void setNombre(String nombre) {
            this.nombre = nombre;
        }

        public int getCantidad() {
            return cantidad;
        }

        public void setCantidad(int cantidad) {
            this.cantidad = cantidad;
        }

        public BigDecimal getValor() {
            return valor;
        }

        /**
         * Valor vendido formateado para mostrar en pantalla.
         */
        public String getValorTexto() {
            return com.etherware.comun.util.Formato.moneda(valor);
        }

        public void setValor(BigDecimal valor) {
            this.valor = valor;
        }
    }

    /**
     * Ítem de inventario con stock en alerta.
     */
    public static class AlertaStock {

        private String tipo;
        private String nombre;
        private int stockActual;
        private int stockMinimo;

        public String getTipo() {
            return tipo;
        }

        public void setTipo(String tipo) {
            this.tipo = tipo;
        }

        public String getNombre() {
            return nombre;
        }

        public void setNombre(String nombre) {
            this.nombre = nombre;
        }

        public int getStockActual() {
            return stockActual;
        }

        public void setStockActual(int stockActual) {
            this.stockActual = stockActual;
        }

        public int getStockMinimo() {
            return stockMinimo;
        }

        public void setStockMinimo(int stockMinimo) {
            this.stockMinimo = stockMinimo;
        }
    }
}
