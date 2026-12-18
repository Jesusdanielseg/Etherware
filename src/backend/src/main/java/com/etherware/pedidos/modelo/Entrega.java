package com.etherware.pedidos.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entrega de un pedido asignada a un repartidor, con su estado y datos de confirmación.
 */
public class Entrega {

    private int idEntrega;
    private int idPedido;
    private int idCliente;
    private String nombreCliente;
    private String telefonoCliente;
    private String direccionEntrega;
    private BigDecimal totalPedido;
    private String estadoPagoPedido;
    private String estadoPedido;
    private int idRepartidor;
    private String nombreRepartidor;
    private Integer idRuta;
    private String nombreRuta;
    private Integer ordenVisita;
    private String estado;
    private LocalDateTime fechaAsignacion;
    private LocalDateTime fechaSalida;
    private LocalDateTime fechaConfirmacion;
    private String nombreRecibe;
    private String notaConfirmacion;
    private String novedad;
    private LocalDateTime fechaActualizacion;

    public Entrega() {
    }

    /**
     * Fecha de asignación formateada para mostrar en pantalla.
     */
    public String getFechaAsignacionTexto() {
        return com.etherware.comun.util.Formato.fechaHora(fechaAsignacion);
    }

    /**
     * Total del pedido formateado para mostrar en pantalla.
     */
    public String getTotalPedidoTexto() {
        return com.etherware.comun.util.Formato.moneda(totalPedido);
    }

    /**
     * Texto legible del estado de la entrega.
     */
    public String getEstadoTexto() {
        return estado == null ? "" : estado.replace('_', ' ');
    }

    public int getIdEntrega() {
        return idEntrega;
    }

    public void setIdEntrega(int idEntrega) {
        this.idEntrega = idEntrega;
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

    public String getDireccionEntrega() {
        return direccionEntrega;
    }

    public void setDireccionEntrega(String direccionEntrega) {
        this.direccionEntrega = direccionEntrega;
    }

    public BigDecimal getTotalPedido() {
        return totalPedido;
    }

    public void setTotalPedido(BigDecimal totalPedido) {
        this.totalPedido = totalPedido;
    }

    public String getEstadoPagoPedido() {
        return estadoPagoPedido;
    }

    public void setEstadoPagoPedido(String estadoPagoPedido) {
        this.estadoPagoPedido = estadoPagoPedido;
    }

    public String getEstadoPedido() {
        return estadoPedido;
    }

    public void setEstadoPedido(String estadoPedido) {
        this.estadoPedido = estadoPedido;
    }

    public int getIdRepartidor() {
        return idRepartidor;
    }

    public void setIdRepartidor(int idRepartidor) {
        this.idRepartidor = idRepartidor;
    }

    public String getNombreRepartidor() {
        return nombreRepartidor;
    }

    public void setNombreRepartidor(String nombreRepartidor) {
        this.nombreRepartidor = nombreRepartidor;
    }

    public Integer getIdRuta() {
        return idRuta;
    }

    public void setIdRuta(Integer idRuta) {
        this.idRuta = idRuta;
    }

    public String getNombreRuta() {
        return nombreRuta;
    }

    public void setNombreRuta(String nombreRuta) {
        this.nombreRuta = nombreRuta;
    }

    public Integer getOrdenVisita() {
        return ordenVisita;
    }

    public void setOrdenVisita(Integer ordenVisita) {
        this.ordenVisita = ordenVisita;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaAsignacion() {
        return fechaAsignacion;
    }

    public void setFechaAsignacion(LocalDateTime fechaAsignacion) {
        this.fechaAsignacion = fechaAsignacion;
    }

    public LocalDateTime getFechaSalida() {
        return fechaSalida;
    }

    public void setFechaSalida(LocalDateTime fechaSalida) {
        this.fechaSalida = fechaSalida;
    }

    public LocalDateTime getFechaConfirmacion() {
        return fechaConfirmacion;
    }

    public void setFechaConfirmacion(LocalDateTime fechaConfirmacion) {
        this.fechaConfirmacion = fechaConfirmacion;
    }

    public String getNombreRecibe() {
        return nombreRecibe;
    }

    public void setNombreRecibe(String nombreRecibe) {
        this.nombreRecibe = nombreRecibe;
    }

    public String getNotaConfirmacion() {
        return notaConfirmacion;
    }

    public void setNotaConfirmacion(String notaConfirmacion) {
        this.notaConfirmacion = notaConfirmacion;
    }

    public String getNovedad() {
        return novedad;
    }

    public void setNovedad(String novedad) {
        this.novedad = novedad;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }
}
