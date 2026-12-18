package com.etherware.pedidos.modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Ruta de reparto programada para un repartidor en una fecha determinada.
 */
public class Ruta {

    private int idRuta;
    private int idUsuario;
    private String nombreRepartidor;
    private String nombre;
    private LocalDate fecha;
    private LocalDateTime fechaCreacion;
    private int totalEntregas;

    public Ruta() {
    }

    /**
     * Fecha de la ruta formateada para mostrar en pantalla.
     */
    public String getFechaTexto() {
        return com.etherware.comun.util.Formato.fecha(fecha);
    }

    public int getIdRuta() {
        return idRuta;
    }

    public void setIdRuta(int idRuta) {
        this.idRuta = idRuta;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombreRepartidor() {
        return nombreRepartidor;
    }

    public void setNombreRepartidor(String nombreRepartidor) {
        this.nombreRepartidor = nombreRepartidor;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public int getTotalEntregas() {
        return totalEntregas;
    }

    public void setTotalEntregas(int totalEntregas) {
        this.totalEntregas = totalEntregas;
    }
}
