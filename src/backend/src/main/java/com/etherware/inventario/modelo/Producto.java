package com.etherware.inventario.modelo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Producto vendible del catálogo de Fresitas. Su stock solo cambia mediante movimientos.
 */
public class Producto implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idProducto;
    private String nombre;
    private String categoria;
    private String unidad;
    private int stockActual;
    private int stockMinimo;
    private BigDecimal precio;
    private String imagenUrl;
    private boolean activo;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    public Producto() {
    }

    /**
     * Indica si el producto está en alerta de stock bajo (cantidad menor o igual al mínimo).
     */
    public boolean isStockBajo() {
        return stockActual <= stockMinimo;
    }

    /**
     * Precio del producto formateado para mostrar en pantalla.
     */
    public String getPrecioTexto() {
        return com.etherware.comun.util.Formato.moneda(precio);
    }

    /**
     * Valor estimado del inventario disponible a precio de venta.
     */
    public BigDecimal getValorInventario() {
        return precio == null ? BigDecimal.ZERO
                : precio.multiply(BigDecimal.valueOf(stockActual));
    }

    /**
     * Valor del inventario formateado para mostrar en pantalla.
     */
    public String getValorInventarioTexto() {
        return com.etherware.comun.util.Formato.moneda(getValorInventario());
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getUnidad() {
        return unidad;
    }

    public void setUnidad(String unidad) {
        this.unidad = unidad;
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

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }
}
