package com.etherware.springboot.controlador;

import com.etherware.springboot.config.RequiereRol;
import com.etherware.springboot.dto.Respuestas.ResumenDashboard;
import com.etherware.springboot.servicio.DashboardServicio;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Tablero administrativo con indicadores del negocio. */
@RestController
@RequestMapping("/api/dashboard")
@RequiereRol(1)
public class DashboardControlador {

    private final DashboardServicio dashboardServicio;

    public DashboardControlador(DashboardServicio dashboardServicio) {
        this.dashboardServicio = dashboardServicio;
    }

    @GetMapping
    public ResumenDashboard resumen(@RequestParam(required = false) String desde,
            @RequestParam(required = false) String hasta) {
        return dashboardServicio.resumen(desde, hasta);
    }
}
