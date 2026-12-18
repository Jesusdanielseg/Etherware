package com.etherware.inventario.modelo;

import java.math.BigDecimal;

/**
 * Fila consolidada del reporte de inventario (producto o insumo).
 */
public class FilaReporteInventario {

    private String tipo;
    private String nombre;
    private String categoria;
    private String unidad;
    private int stockActual;
    private int stockMinimo;
    private BigDecimal valorUnitario;
    private BigDecimal valorTotal;
    private boolean alerta;

    public FilaReporteInventario() {
    }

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

    public BigDecimal getValorUnitario() {
        return valorUnitario;
    }

    /**
     * Valor unitario formateado para mostrar en pantalla.
     */
    public String getValorUnitarioTexto() {
        return com.etherware.comun.util.Formato.moneda(valorUnitario);
    }

    /**
     * Valor total formateado para mostrar en pantalla.
     */
    public String getValorTotalTexto() {
        return com.etherware.comun.util.Formato.moneda(valorTotal);
    }

    public void setValorUnitario(BigDecimal valorUnitario) {
        this.valorUnitario = valorUnitario;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }

    public boolean isAlerta() {
        return alerta;
    }

    public void setAlerta(boolean alerta) {
        this.alerta = alerta;
    }
}
