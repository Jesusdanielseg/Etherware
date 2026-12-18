package com.etherware.springboot.controlador;

import com.etherware.springboot.config.RequiereRol;
import com.etherware.springboot.dto.Peticiones.InsumoGuardar;
import com.etherware.springboot.dto.Peticiones.MovimientoPeticion;
import com.etherware.springboot.dto.Peticiones.ProductoGuardar;
import com.etherware.springboot.dto.Respuestas.Mensaje;
import com.etherware.springboot.dto.Respuestas.ProductoAlerta;
import com.etherware.springboot.dto.Respuestas.ReporteInventario;
import com.etherware.springboot.modelo.Insumo;
import com.etherware.springboot.modelo.MovimientoInventario;
import com.etherware.springboot.modelo.Producto;
import com.etherware.springboot.modelo.Usuario;
import com.etherware.springboot.servicio.InventarioServicio;
import com.etherware.springboot.util.ExportadorXlsx;
import com.etherware.springboot.util.Parametros;
import com.etherware.springboot.util.ReporteInventarioPdf;
import java.util.List;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Gestión de productos, insumos, movimientos, alertas y reportes de inventario. */
@RestController
@RequestMapping("/api/inventario")
@RequiereRol({1, 2})
public class InventarioControlador {

    private final InventarioServicio inventarioServicio;

    public InventarioControlador(InventarioServicio inventarioServicio) {
        this.inventarioServicio = inventarioServicio;
    }

    @GetMapping("/productos")
    public List<Producto> productos(@RequestParam(required = false) String q,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String alerta,
            @RequestParam(required = false) String activos) {
        return inventarioServicio.listarProductos(q, categoria, alerta, activos);
    }

    @PostMapping("/productos")
    public Producto guardarProducto(@RequestBody ProductoGuardar peticion) {
        return inventarioServicio.guardarProducto(peticion);
    }

    @DeleteMapping("/productos/{id}")
    public Mensaje eliminarProducto(@PathVariable Integer id) {
        inventarioServicio.eliminarProducto(Parametros.idRequerido(id, "producto"));
        return new Mensaje("Producto eliminado correctamente.");
    }

    @GetMapping("/insumos")
    public List<Insumo> insumos(@RequestParam(required = false) String q,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String alerta,
            @RequestParam(required = false) String activos) {
        return inventarioServicio.listarInsumos(q, categoria, alerta, activos);
    }

    @PostMapping("/insumos")
    public Insumo guardarInsumo(@RequestBody InsumoGuardar peticion) {
        return inventarioServicio.guardarInsumo(peticion);
    }

    @DeleteMapping("/insumos/{id}")
    public Mensaje eliminarInsumo(@PathVariable Integer id) {
        inventarioServicio.eliminarInsumo(Parametros.idRequerido(id, "insumo"));
        return new Mensaje("Insumo eliminado correctamente.");
    }

    @GetMapping("/movimientos")
    public List<MovimientoInventario> movimientos(@RequestParam(required = false) String q,
            @RequestParam(required = false) String tipo) {
        return inventarioServicio.listarMovimientos(q, tipo);
    }

    @PostMapping("/movimientos")
    public MovimientoInventario registrarMovimiento(@RequestBody MovimientoPeticion peticion,
            @RequestAttribute("usuarioActual") Usuario actor) {
        return inventarioServicio.registrarMovimiento(peticion, actor);
    }

    @GetMapping("/alertas")
    public List<ProductoAlerta> alertas() {
        return inventarioServicio.listarAlertas();
    }

    @GetMapping("/reporte")
    public ReporteInventario reporte(@RequestParam(required = false) String categoria,
            @RequestParam(required = false) String desde,
            @RequestParam(required = false) String hasta) {
        return inventarioServicio.generarReporte(categoria, desde, hasta);
    }

    @GetMapping("/reporte/pdf")
    public ResponseEntity<byte[]> reportePdf(@RequestParam(required = false) String categoria,
            @RequestParam(required = false) String desde,
            @RequestParam(required = false) String hasta) {
        ReporteInventario reporte = inventarioServicio.generarReporte(categoria, desde, hasta);
        byte[] contenido = ReporteInventarioPdf.generar(reporte);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("reporte-inventario.pdf").build());
        return ResponseEntity.ok().headers(headers).body(contenido);
    }

    @GetMapping("/reporte/xlsx")
    public ResponseEntity<byte[]> reporteXlsx(@RequestParam(required = false) String categoria,
            @RequestParam(required = false) String desde,
            @RequestParam(required = false) String hasta) {
        ReporteInventario reporte = inventarioServicio.generarReporte(categoria, desde, hasta);
        byte[] contenido = ExportadorXlsx.generar("Reporte de inventario",
                inventarioServicio.encabezadosXlsx(), inventarioServicio.filasXlsx(reporte));
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("reporte-inventario.xlsx").build());
        return ResponseEntity.ok().headers(headers).body(contenido);
    }
}
