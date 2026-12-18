package com.etherware.crm.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Lead del CRM con datos de contacto, segmentación y seguimiento comercial.
 */
public class Lead implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idLead;
    private int idUsuario;
    private String nombreUsuario;
    private String nombre;
    private String telefono;
    private String origen;
    private String zona;
    private String temperatura;
    private String estado;
    private LocalDateTime ultimoContacto;
    private Integer idUsuarioActualizacion;
    private String nombreUsuarioActualizacion;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    public Lead() {
    }

    /**
     * Estado legible para mostrar en pantalla.
     */
    public String getEstadoTexto() {
        return estado == null ? "" : estado.substring(0, 1)
                + estado.substring(1).toLowerCase();
    }

    /**
     * Último contacto formateado para mostrar en pantalla.
     */
    public String getUltimoContactoTexto() {
        return ultimoContacto == null ? "Sin contacto" : com.etherware.comun.util.Formato.fechaHora(ultimoContacto);
    }

    public int getIdLead() {
        return idLead;
    }

    public void setIdLead(int idLead) {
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

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getOrigen() {
        return origen;
    }

    public void setOrigen(String origen) {
        this.origen = origen;
    }

    public String getZona() {
        return zona;
    }

    public void setZona(String zona) {
        this.zona = zona;
    }

    public String getTemperatura() {
        return temperatura;
    }

    public void setTemperatura(String temperatura) {
        this.temperatura = temperatura;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDateTime getUltimoContacto() {
        return ultimoContacto;
    }

    public void setUltimoContacto(LocalDateTime ultimoContacto) {
        this.ultimoContacto = ultimoContacto;
    }

    public Integer getIdUsuarioActualizacion() {
        return idUsuarioActualizacion;
    }

    public void setIdUsuarioActualizacion(Integer idUsuarioActualizacion) {
        this.idUsuarioActualizacion = idUsuarioActualizacion;
    }

    public String getNombreUsuarioActualizacion() {
        return nombreUsuarioActualizacion;
    }

    public void setNombreUsuarioActualizacion(String nombreUsuarioActualizacion) {
        this.nombreUsuarioActualizacion = nombreUsuarioActualizacion;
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
