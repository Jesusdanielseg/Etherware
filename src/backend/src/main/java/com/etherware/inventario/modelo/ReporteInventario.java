package com.etherware.inventario.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Reporte de existencias y costos generado en un instante determinado.
 */
public class ReporteInventario {

    private LocalDateTime fechaGeneracion;
    private String categoria;
    private String desdeTexto;
    private String hastaTexto;
    private final List<FilaReporteInventario> filas = new ArrayList<>();

    public LocalDateTime getFechaGeneracion() {
        return fechaGeneracion;
    }

    public void setFechaGeneracion(LocalDateTime fechaGeneracion) {
        this.fechaGeneracion = fechaGeneracion;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getDesdeTexto() {
        return desdeTexto;
    }

    public void setDesdeTexto(String desdeTexto) {
        this.desdeTexto = desdeTexto;
    }

    public String getHastaTexto() {
        return hastaTexto;
    }

    public void setHastaTexto(String hastaTexto) {
        this.hastaTexto = hastaTexto;
    }

    public List<FilaReporteInventario> getFilas() {
        return filas;
    }

    /**
     * Suma el valor estimado de todas las filas del reporte.
     */
    public BigDecimal getValorTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (FilaReporteInventario fila : filas) {
            if (fila.getValorTotal() != null) {
                total = total.add(fila.getValorTotal());
            }
        }
        return total;
    }

    /**
     * Fecha y hora de generación formateada para mostrar en pantalla.
     */
    public String getFechaGeneracionTexto() {
        return com.etherware.comun.util.Formato.fechaHora(fechaGeneracion);
    }

    /**
     * Valor total formateado para mostrar en pantalla.
     */
    public String getValorTotalTexto() {
        return com.etherware.comun.util.Formato.moneda(getValorTotal());
    }

    /**
     * Cuenta las filas que se encuentran en alerta de stock bajo.
     */
    public int getTotalAlertas() {
        int total = 0;
        for (FilaReporteInventario fila : filas) {
            if (fila.isAlerta()) {
                total++;
            }
        }
        return total;
    }
}
