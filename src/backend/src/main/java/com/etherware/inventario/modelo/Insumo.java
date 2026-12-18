package com.etherware.inventario.modelo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Insumo utilizado para elaborar o empacar productos. Es distinto de un producto vendible.
 */
public class Insumo implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idInsumo;
    private String nombre;
    private String categoria;
    private String unidad;
    private int stockActual;
    private int stockMinimo;
    private BigDecimal costoUnitario;
    private boolean activo;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    public Insumo() {
    }

    /**
     * Indica si el insumo está en alerta de stock bajo.
     */
    public boolean isStockBajo() {
        return stockActual <= stockMinimo;
    }

    /**
     * Costo estimado del inventario disponible del insumo.
     */
    public BigDecimal getValorInventario() {
        return costoUnitario == null ? BigDecimal.ZERO
                : costoUnitario.multiply(BigDecimal.valueOf(stockActual));
    }

    /**
     * Costo unitario formateado para mostrar en pantalla.
     */
    public String getCostoUnitarioTexto() {
        return com.etherware.comun.util.Formato.moneda(costoUnitario);
    }

    /**
     * Valor del inventario formateado para mostrar en pantalla.
     */
    public String getValorInventarioTexto() {
        return com.etherware.comun.util.Formato.moneda(getValorInventario());
    }

    public int getIdInsumo() {
        return idInsumo;
    }

    public void setIdInsumo(int idInsumo) {
        this.idInsumo = idInsumo;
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

    public BigDecimal getCostoUnitario() {
        return costoUnitario;
    }

    public void setCostoUnitario(BigDecimal costoUnitario) {
        this.costoUnitario = costoUnitario;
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
