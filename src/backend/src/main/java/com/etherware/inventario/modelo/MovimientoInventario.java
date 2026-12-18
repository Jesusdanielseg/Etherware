package com.etherware.inventario.modelo;

import java.time.LocalDateTime;

/**
 * Movimiento de entrada, salida o devolución que afecta el stock de un producto o insumo.
 */
public class MovimientoInventario {

    private int idMovimiento;
    private Integer idProducto;
    private Integer idInsumo;
    private int idUsuario;
    private String nombreUsuario;
    private String nombreItem;
    private String tipoMovimiento;
    private int cantidad;
    private String nota;
    private LocalDateTime fecha;

    public MovimientoInventario() {
    }

    /**
     * Descripción del ítem afectado para las tablas de consulta.
     */
    public String getDescripcionItem() {
        String tipo = idProducto != null ? "Producto" : "Insumo";
        return nombreItem == null ? tipo : tipo + ": " + nombreItem;
    }

    /**
     * Fecha del movimiento formateada para mostrar en pantalla.
     */
    public String getFechaTexto() {
        return com.etherware.comun.util.Formato.fechaHora(fecha);
    }

    public int getIdMovimiento() {
        return idMovimiento;
    }

    public void setIdMovimiento(int idMovimiento) {
        this.idMovimiento = idMovimiento;
    }

    public Integer getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Integer idProducto) {
        this.idProducto = idProducto;
    }

    public Integer getIdInsumo() {
        return idInsumo;
    }

    public void setIdInsumo(Integer idInsumo) {
        this.idInsumo = idInsumo;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String getNombreItem() {
        return nombreItem;
    }

    public void setNombreItem(String nombreItem) {
        this.nombreItem = nombreItem;
    }

    public String getTipoMovimiento() {
        return tipoMovimiento;
    }

    public void setTipoMovimiento(String tipoMovimiento) {
        this.tipoMovimiento = tipoMovimiento;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public String getNota() {
        return nota;
    }

    public void setNota(String nota) {
        this.nota = nota;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }
}
