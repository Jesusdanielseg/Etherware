package com.etherware.pedidos.modelo;

import java.math.BigDecimal;

/**
 * Línea de producto de un pedido con cantidad y precio unitario histórico.
 */
public class DetallePedido {

    private int idDetalle;
    private int idPedido;
    private int idProducto;
    private String nombreProducto;
    private int cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal subtotal;

    public DetallePedido() {
    }

    public DetallePedido(int idProducto, int cantidad) {
        this.idProducto = idProducto;
        this.cantidad = cantidad;
    }

    /**
     * Calcula el subtotal cuando la base de datos no lo ha cargado todavía.
     */
    public BigDecimal getSubtotal() {
        if (subtotal != null) {
            return subtotal;
        }
        if (precioUnitario == null) {
            return BigDecimal.ZERO;
        }
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }

    /**
     * Precio unitario formateado para mostrar en pantalla.
     */
    public String getPrecioUnitarioTexto() {
        return com.etherware.comun.util.Formato.moneda(precioUnitario);
    }

    /**
     * Subtotal formateado para mostrar en pantalla.
     */
    public String getSubtotalTexto() {
        return com.etherware.comun.util.Formato.moneda(getSubtotal());
    }

    public int getIdDetalle() {
        return idDetalle;
    }

    public void setIdDetalle(int idDetalle) {
        this.idDetalle = idDetalle;
    }

    public int getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}
