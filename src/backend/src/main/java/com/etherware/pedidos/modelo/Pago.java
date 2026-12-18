package com.etherware.pedidos.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Registro del pago asociado a un pedido, con validación manual por WhatsApp.
 */
public class Pago {

    private int idPago;
    private int idPedido;
    private BigDecimal monto;
    private String metodo;
    private String referenciaComprobante;
    private String estado;
    private String observacion;
    private Integer idUsuarioValida;
    private String nombreUsuarioValida;
    private LocalDateTime fechaRegistro;
    private LocalDateTime fechaValidacion;

    public Pago() {
    }

    /**
     * Fecha de validación formateada para mostrar en pantalla.
     */
    public String getFechaValidacionTexto() {
        return fechaValidacion == null ? "Sin validar"
                : com.etherware.comun.util.Formato.fechaHora(fechaValidacion);
    }

    /**
     * Monto formateado para mostrar en pantalla.
     */
    public String getMontoTexto() {
        return com.etherware.comun.util.Formato.moneda(monto);
    }

    /**
     * Texto legible del estado del pago.
     */
    public String getEstadoTexto() {
        if ("VALIDADO".equals(estado)) {
            return "Validado";
        }
        if ("RECHAZADO".equals(estado)) {
            return "Rechazado";
        }
        return "Pendiente";
    }

    public int getIdPago() {
        return idPago;
    }

    public void setIdPago(int idPago) {
        this.idPago = idPago;
    }

    public int getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public String getMetodo() {
        return metodo;
    }

    public void setMetodo(String metodo) {
        this.metodo = metodo;
    }

    public String getReferenciaComprobante() {
        return referenciaComprobante;
    }

    public void setReferenciaComprobante(String referenciaComprobante) {
        this.referenciaComprobante = referenciaComprobante;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public Integer getIdUsuarioValida() {
        return idUsuarioValida;
    }

    public void setIdUsuarioValida(Integer idUsuarioValida) {
        this.idUsuarioValida = idUsuarioValida;
    }

    public String getNombreUsuarioValida() {
        return nombreUsuarioValida;
    }

    public void setNombreUsuarioValida(String nombreUsuarioValida) {
        this.nombreUsuarioValida = nombreUsuarioValida;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public LocalDateTime getFechaValidacion() {
        return fechaValidacion;
    }

    public void setFechaValidacion(LocalDateTime fechaValidacion) {
        this.fechaValidacion = fechaValidacion;
    }
}
