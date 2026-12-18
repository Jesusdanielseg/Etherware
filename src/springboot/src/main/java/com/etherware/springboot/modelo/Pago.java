package com.etherware.springboot.modelo;

import com.etherware.springboot.util.Formato;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Pago asociado a un pedido, validado manualmente por un Vendedor o Administrador.
 */
@Entity
@Table(name = "pagos")
public class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pago")
    private Integer idPago;

    @Column(name = "id_pedido", nullable = false, unique = true)
    private Integer idPedido;

    @Column(name = "monto", nullable = false, precision = 12, scale = 2)
    private BigDecimal monto;

    @Column(name = "metodo", nullable = false, length = 30)
    private String metodo;

    @Column(name = "referencia_comprobante", length = 100)
    private String referenciaComprobante;

    @Column(name = "estado", nullable = false, length = 10)
    private String estado = "PENDIENTE";

    @Column(name = "observacion", length = 255)
    private String observacion;

    @Column(name = "id_usuario_valida")
    private Integer idUsuarioValida;

    @Column(name = "fecha_registro", insertable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    @Column(name = "fecha_validacion")
    private LocalDateTime fechaValidacion;

    @Transient
    private String nombreUsuarioValida;

    public Integer getIdPago() {
        return idPago;
    }

    public void setIdPago(Integer idPago) {
        this.idPago = idPago;
    }

    public Integer getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(Integer idPedido) {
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

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public LocalDateTime getFechaValidacion() {
        return fechaValidacion;
    }

    public void setFechaValidacion(LocalDateTime fechaValidacion) {
        this.fechaValidacion = fechaValidacion;
    }

    public String getNombreUsuarioValida() {
        return nombreUsuarioValida;
    }

    public void setNombreUsuarioValida(String nombreUsuarioValida) {
        this.nombreUsuarioValida = nombreUsuarioValida;
    }

    public String getMontoTexto() {
        return Formato.moneda(monto);
    }

    public String getEstadoTexto() {
        return estado == null ? "" : estado.replace('_', ' ');
    }

    public String getFechaValidacionTexto() {
        return fechaValidacion == null ? "Pendiente de validación" : Formato.fechaHora(fechaValidacion);
    }
}
