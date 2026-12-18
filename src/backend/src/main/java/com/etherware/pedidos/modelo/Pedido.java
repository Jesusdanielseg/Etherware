package com.etherware.pedidos.modelo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Pedido comercial de un cliente con sus estados de pago y entrega.
 */
public class Pedido implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idPedido;
    private int idCliente;
    private String nombreCliente;
    private String telefonoCliente;
    private Integer idLead;
    private int idUsuario;
    private String nombreUsuario;
    private String estadoPago;
    private String estadoEntrega;
    private BigDecimal total;
    private String enlaceWhatsapp;
    private String direccionEntrega;
    private Integer idUsuarioActualizacion;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    public Pedido() {
    }

    /**
     * Fecha de creación formateada para mostrar en pantalla.
     */
    public String getFechaCreacionTexto() {
        return com.etherware.comun.util.Formato.fechaHora(fechaCreacion);
    }

    /**
     * Total del pedido formateado para mostrar en pantalla.
     */
    public String getTotalTexto() {
        return com.etherware.comun.util.Formato.moneda(total);
    }

    /**
     * Texto legible del estado de pago.
     */
    public String getEstadoPagoTexto() {
        if ("VALIDADO".equals(estadoPago)) {
            return "Validado";
        }
        if ("RECHAZADO".equals(estadoPago)) {
            return "Rechazado";
        }
        return "Pendiente";
    }

    /**
     * Texto legible del estado de entrega.
     */
    public String getEstadoEntregaTexto() {
        if (estadoEntrega == null) {
            return "";
        }
        return estadoEntrega.replace('_', ' ');
    }

    public int getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getTelefonoCliente() {
        return telefonoCliente;
    }

    public void setTelefonoCliente(String telefonoCliente) {
        this.telefonoCliente = telefonoCliente;
    }

    public Integer getIdLead() {
        return idLead;
    }

    public void setIdLead(Integer idLead) {
        this.idLead = idLead;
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

    public String getEstadoPago() {
        return estadoPago;
    }

    public void setEstadoPago(String estadoPago) {
        this.estadoPago = estadoPago;
    }

    public String getEstadoEntrega() {
        return estadoEntrega;
    }

    public void setEstadoEntrega(String estadoEntrega) {
        this.estadoEntrega = estadoEntrega;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public String getEnlaceWhatsapp() {
        return enlaceWhatsapp;
    }

    public void setEnlaceWhatsapp(String enlaceWhatsapp) {
        this.enlaceWhatsapp = enlaceWhatsapp;
    }

    public String getDireccionEntrega() {
        return direccionEntrega;
    }

    public void setDireccionEntrega(String direccionEntrega) {
        this.direccionEntrega = direccionEntrega;
    }

    public Integer getIdUsuarioActualizacion() {
        return idUsuarioActualizacion;
    }

    public void setIdUsuarioActualizacion(Integer idUsuarioActualizacion) {
        this.idUsuarioActualizacion = idUsuarioActualizacion;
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
