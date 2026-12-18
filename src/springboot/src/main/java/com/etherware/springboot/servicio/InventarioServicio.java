package com.etherware.springboot.servicio;

import com.etherware.springboot.dto.Peticiones.InsumoGuardar;
import com.etherware.springboot.dto.Peticiones.MovimientoPeticion;
import com.etherware.springboot.dto.Peticiones.ProductoGuardar;
import com.etherware.springboot.dto.Respuestas.CatalogoVista;
import com.etherware.springboot.dto.Respuestas.FilaReporte;
import com.etherware.springboot.dto.Respuestas.ProductoAlerta;
import com.etherware.springboot.dto.Respuestas.ReporteInventario;
import com.etherware.springboot.modelo.Insumo;
import com.etherware.springboot.modelo.MovimientoInventario;
import com.etherware.springboot.modelo.Producto;
import com.etherware.springboot.modelo.Usuario;
import com.etherware.springboot.repositorio.InsumoRepositorio;
import com.etherware.springboot.repositorio.MovimientoInventarioRepositorio;
import com.etherware.springboot.repositorio.ProductoRepositorio;
import com.etherware.springboot.repositorio.UsuarioRepositorio;
import com.etherware.springboot.util.ConfiguracionNegocio;
import com.etherware.springboot.util.Formato;
import com.etherware.springboot.util.Validador;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Gestiona productos, insumos, movimientos de stock, alertas y reportes.
 */
@Service
public class InventarioServicio {

    private final ProductoRepositorio productoRepositorio;
    private final InsumoRepositorio insumoRepositorio;
    private final MovimientoInventarioRepositorio movimientoRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;

    public InventarioServicio(ProductoRepositorio productoRepositorio,
            InsumoRepositorio insumoRepositorio,
            MovimientoInventarioRepositorio movimientoRepositorio,
            UsuarioRepositorio usuarioRepositorio) {
        this.productoRepositorio = productoRepositorio;
        this.insumoRepositorio = insumoRepositorio;
        this.movimientoRepositorio = movimientoRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    /** Lista productos con filtros opcionales de búsqueda, categoría y alerta. */
    @Transactional(readOnly = true)
    public List<Producto> listarProductos(String q, String categoria, String alerta,
            String activos) {
        String texto = q == null ? "" : q.trim().toLowerCase();
        boolean soloAlerta = "true".equalsIgnoreCase(alerta) || "1".equals(alerta);
        boolean soloActivos = "true".equalsIgnoreCase(activos) || "1".equals(activos);
        return productoRepositorio.findAllByOrderByNombreAsc().stream()
                .filter(p -> !soloActivos || p.isActivo())
                .filter(p -> categoria == null || categoria.isBlank()
                        || categoria.equalsIgnoreCase(p.getCategoria()))
                .filter(p -> !soloAlerta || p.isStockBajo())
                .filter(p -> texto.isEmpty()
                        || contiene(p.getNombre(), texto) || contiene(p.getCategoria(), texto))
                .toList();
    }

    /** Lista insumos con filtros opcionales de búsqueda, categoría y alerta. */
    @Transactional(readOnly = true)
    public List<Insumo> listarInsumos(String q, String categoria, String alerta,
            String activos) {
        String texto = q == null ? "" : q.trim().toLowerCase();
        boolean soloAlerta = "true".equalsIgnoreCase(alerta) || "1".equals(alerta);
        boolean soloActivos = "true".equalsIgnoreCase(activos) || "1".equals(activos);
        return insumoRepositorio.findAllByOrderByNombreAsc().stream()
                .filter(i -> !soloActivos || i.isActivo())
                .filter(i -> categoria == null || categoria.isBlank()
                        || categoria.equalsIgnoreCase(i.getCategoria()))
                .filter(i -> !soloAlerta || i.isStockBajo())
                .filter(i -> texto.isEmpty()
                        || contiene(i.getNombre(), texto) || contiene(i.getCategoria(), texto))
                .toList();
    }

    private static boolean contiene(String valor, String texto) {
        return valor != null && valor.toLowerCase().contains(texto);
    }

    /** Crea o actualiza un producto sin modificar directamente su stock. */
    @Transactional
    public Producto guardarProducto(ProductoGuardar peticion) {
        boolean editando = peticion.idProducto() != null;
        Producto producto = editando
                ? productoRepositorio.findById(peticion.idProducto())
                        .orElseThrow(() -> new IllegalArgumentException(
                                "El producto solicitado no existe."))
                : new Producto();
        String nombre = Validador.requerido(peticion.nombre(), "nombre", 120);
        String categoria = Validador.requerido(peticion.categoria(), "categoría", 60);
        String unidad = Validador.requerido(
                peticion.unidad() == null || peticion.unidad().isBlank()
                        ? "Unidad" : peticion.unidad(), "unidad", 30);
        BigDecimal precio = Validador.decimalNoNegativo(texto(peticion.precio()), "precio");
        Integer stockMinimo = peticion.stockMinimo() == null
                ? (editando ? producto.getStockMinimo() : 5)
                : Validador.enteroNoNegativo(String.valueOf(peticion.stockMinimo()),
                        "stock mínimo");
        String imagen = Validador.opcional(peticion.imagenUrl(), "URL de imagen", 255);
        if (productoRepositorio.existsByNombreIgnoreCaseAndIdProductoNot(nombre,
                editando ? producto.getIdProducto() : -1)) {
            throw new IllegalArgumentException("Ya existe un producto con ese nombre.");
        }
        producto.setNombre(nombre);
        producto.setCategoria(categoria);
        producto.setUnidad(unidad);
        producto.setPrecio(precio);
        producto.setStockMinimo(stockMinimo);
        producto.setImagenUrl(imagen);
        producto.setActivo(peticion.activo() == null
                ? (editando ? producto.isActivo() : true) : peticion.activo());
        if (!editando) {
            producto.setStockActual(0);
        }
        return productoRepositorio.save(producto);
    }

    /** Elimina un producto si no tiene pedidos ni movimientos asociados. */
    @Transactional
    public void eliminarProducto(Integer idProducto) {
        Producto producto = productoRepositorio.findById(idProducto)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El producto solicitado no existe."));
        try {
            productoRepositorio.delete(producto);
            productoRepositorio.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException(
                    "No se puede eliminar el producto porque tiene pedidos o movimientos asociados.");
        }
    }

    /** Crea o actualiza un insumo conservando su stock actual. */
    @Transactional
    public Insumo guardarInsumo(InsumoGuardar peticion) {
        boolean editando = peticion.idInsumo() != null;
        Insumo insumo = editando
                ? insumoRepositorio.findById(peticion.idInsumo())
                        .orElseThrow(() -> new IllegalArgumentException(
                                "El insumo solicitado no existe."))
                : new Insumo();
        String nombre = Validador.requerido(peticion.nombre(), "nombre", 120);
        String categoria = Validador.requerido(peticion.categoria(), "categoría", 60);
        String unidad = Validador.requerido(
                peticion.unidad() == null || peticion.unidad().isBlank()
                        ? "Unidad" : peticion.unidad(), "unidad", 30);
        BigDecimal costo = Validador.decimalNoNegativo(texto(peticion.costoUnitario()),
                "costo unitario");
        Integer stockMinimo = peticion.stockMinimo() == null
                ? (editando ? insumo.getStockMinimo() : 5)
                : Validador.enteroNoNegativo(String.valueOf(peticion.stockMinimo()),
                        "stock mínimo");
        if (insumoRepositorio.existsByNombreIgnoreCaseAndIdInsumoNot(nombre,
                editando ? insumo.getIdInsumo() : -1)) {
            throw new IllegalArgumentException("Ya existe un insumo con ese nombre.");
        }
        insumo.setNombre(nombre);
        insumo.setCategoria(categoria);
        insumo.setUnidad(unidad);
        insumo.setCostoUnitario(costo);
        insumo.setStockMinimo(stockMinimo);
        insumo.setActivo(peticion.activo() == null
                ? (editando ? insumo.isActivo() : true) : peticion.activo());
        if (!editando) {
            insumo.setStockActual(0);
        }
        return insumoRepositorio.save(insumo);
    }

    /** Elimina un insumo si no tiene movimientos asociados. */
    @Transactional
    public void eliminarInsumo(Integer idInsumo) {
        Insumo insumo = insumoRepositorio.findById(idInsumo)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El insumo solicitado no existe."));
        try {
            insumoRepositorio.delete(insumo);
            insumoRepositorio.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException(
                    "No se puede eliminar el insumo porque tiene movimientos asociados.");
        }
    }

    /** Registra una entrada, salida o devolución y actualiza el stock en la misma transacción. */
    @Transactional
    public MovimientoInventario registrarMovimiento(MovimientoPeticion peticion,
            Usuario actor) {
        boolean tieneProducto = peticion.idProducto() != null;
        boolean tieneInsumo = peticion.idInsumo() != null;
        if (tieneProducto == tieneInsumo) {
            throw new IllegalArgumentException(
                    "Selecciona un producto o un insumo, no ambos.");
        }
        String tipo = Validador.opcion(peticion.tipoMovimiento(), "tipo de movimiento",
                "ENTRADA", "SALIDA", "DEVOLUCION");
        int cantidad = Validador.enteroPositivo(texto(peticion.cantidad()), "cantidad");
        String nota = Validador.opcional(peticion.nota(), "nota", 255);
        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setIdUsuario(actor.getIdUsuario());
        movimiento.setTipoMovimiento(tipo);
        movimiento.setCantidad(cantidad);
        movimiento.setNota(nota);
        if (tieneProducto) {
            Producto producto = productoRepositorio.buscarParaActualizar(peticion.idProducto())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "El producto seleccionado no existe."));
            aplicarStock(producto.getStockActual(), producto.getNombre(), tipo, cantidad,
                    producto::setStockActual);
            productoRepositorio.save(producto);
            movimiento.setIdProducto(producto.getIdProducto());
            movimiento.setDescripcionItem(producto.getNombre());
        } else {
            Insumo insumo = insumoRepositorio.buscarParaActualizar(peticion.idInsumo())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "El insumo seleccionado no existe."));
            aplicarStock(insumo.getStockActual(), insumo.getNombre(), tipo, cantidad,
                    insumo::setStockActual);
            insumoRepositorio.save(insumo);
            movimiento.setIdInsumo(insumo.getIdInsumo());
            movimiento.setDescripcionItem(insumo.getNombre());
        }
        movimiento.setNombreUsuario(actor.getNombre());
        return movimientoRepositorio.save(movimiento);
    }

    private interface CambioStock {
        void aplicar(int stock);
    }

    private static void aplicarStock(int stockActual, String nombre, String tipo, int cantidad,
            CambioStock cambio) {
        int nuevoStock;
        if ("SALIDA".equals(tipo)) {
            if (stockActual < cantidad) {
                throw new IllegalArgumentException("Stock insuficiente. Disponible: "
                        + stockActual + " unidades.");
            }
            nuevoStock = stockActual - cantidad;
        } else {
            nuevoStock = stockActual + cantidad;
        }
        cambio.aplicar(nuevoStock);
    }

    private static String texto(Object valor) {
        return valor == null ? "" : valor.toString();
    }

    /** Lista los últimos movimientos con filtros de texto y tipo. */
    @Transactional(readOnly = true)
    public List<MovimientoInventario> listarMovimientos(String q, String tipo) {
        List<MovimientoInventario> movimientos =
                movimientoRepositorio.findTop200ByOrderByFechaDescIdMovimientoDesc();
        Map<Integer, Producto> productos = productoRepositorio.findAll().stream()
                .collect(Collectors.toMap(Producto::getIdProducto, Function.identity()));
        Map<Integer, Insumo> insumos = insumoRepositorio.findAll().stream()
                .collect(Collectors.toMap(Insumo::getIdInsumo, Function.identity()));
        Map<Integer, Usuario> usuarios = usuarioRepositorio.findAll().stream()
                .collect(Collectors.toMap(Usuario::getIdUsuario, Function.identity()));
        String texto = q == null ? "" : q.trim().toLowerCase();
        for (MovimientoInventario movimiento : movimientos) {
            if (movimiento.getIdProducto() != null) {
                Producto producto = productos.get(movimiento.getIdProducto());
                movimiento.setDescripcionItem(
                        producto == null ? "Producto eliminado" : producto.getNombre());
            } else {
                Insumo insumo = insumos.get(movimiento.getIdInsumo());
                movimiento.setDescripcionItem(
                        insumo == null ? "Insumo eliminado" : insumo.getNombre());
            }
            Usuario usuario = usuarios.get(movimiento.getIdUsuario());
            movimiento.setNombreUsuario(
                    usuario == null ? "Usuario" : usuario.getNombre());
        }
        return movimientos.stream()
                .filter(m -> tipo == null || tipo.isBlank()
                        || tipo.equalsIgnoreCase(m.getTipoMovimiento()))
                .filter(m -> texto.isEmpty() || contiene(m.getDescripcionItem(), texto)
                        || contiene(m.getNota(), texto) || contiene(m.getNombreUsuario(), texto))
                .toList();
    }

    /** Calcula el reporte consolidado por categoría y rango de fechas. */
    @Transactional(readOnly = true)
    public ReporteInventario generarReporte(String categoria, String desde, String hasta) {
        LocalDate inicial = Validador.fechaOpcional(desde, "fecha inicial");
        LocalDate finalFecha = Validador.fechaOpcional(hasta, "fecha final");
        if (inicial != null && finalFecha != null && inicial.isAfter(finalFecha)) {
            throw new IllegalArgumentException(
                    "La fecha inicial no puede ser posterior a la fecha final.");
        }
        String categoriaFiltro = categoria == null || categoria.isBlank()
                ? null : categoria.trim();
        boolean hayRango = inicial != null || finalFecha != null;
        LocalDateTime inicio = inicial == null ? LocalDateTime.of(1970, 1, 1, 0, 0)
                : inicial.atStartOfDay();
        LocalDateTime fin = finalFecha == null ? LocalDateTime.of(9999, 1, 1, 0, 0)
                : finalFecha.plusDays(1).atStartOfDay();
        Set<Integer> productosConMovimiento = hayRango
                ? new HashSet<>(movimientoRepositorio.idsProductosConMovimiento(inicio, fin))
                : Set.of();
        Set<Integer> insumosConMovimiento = hayRango
                ? new HashSet<>(movimientoRepositorio.idsInsumosConMovimiento(inicio, fin))
                : Set.of();
        List<FilaReporte> filas = new ArrayList<>();
        for (Producto p : productoRepositorio.findAllByOrderByNombreAsc()) {
            if (!p.isActivo()) {
                continue;
            }
            if (categoriaFiltro != null && !categoriaFiltro.equalsIgnoreCase(p.getCategoria())) {
                continue;
            }
            if (hayRango && !enRango(p.getFechaCreacion(), inicio, fin)
                    && !enRango(p.getFechaActualizacion(), inicio, fin)
                    && !productosConMovimiento.contains(p.getIdProducto())) {
                continue;
            }
            filas.add(crearFila("Producto", p.getNombre(), p.getCategoria(), p.getUnidad(),
                    p.getStockActual(), p.getStockMinimo(), p.getPrecio()));
        }
        for (Insumo i : insumoRepositorio.findAllByOrderByNombreAsc()) {
            if (!i.isActivo()) {
                continue;
            }
            if (categoriaFiltro != null && !categoriaFiltro.equalsIgnoreCase(i.getCategoria())) {
                continue;
            }
            if (hayRango && !enRango(i.getFechaCreacion(), inicio, fin)
                    && !enRango(i.getFechaActualizacion(), inicio, fin)
                    && !insumosConMovimiento.contains(i.getIdInsumo())) {
                continue;
            }
            filas.add(crearFila("Insumo", i.getNombre(), i.getCategoria(), i.getUnidad(),
                    i.getStockActual(), i.getStockMinimo(), i.getCostoUnitario()));
        }
        filas.sort(Comparator.comparing(FilaReporte::tipo).thenComparing(FilaReporte::nombre));
        BigDecimal total = filas.stream().map(FilaReporte::valorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int alertas = (int) filas.stream().filter(FilaReporte::alerta).count();
        LocalDateTime generacion = LocalDateTime.now();
        return new ReporteInventario(generacion.toString(),
                Formato.fechaHora(generacion), categoriaFiltro,
                inicial == null ? null : inicial.toString(),
                finalFecha == null ? null : finalFecha.toString(),
                inicial == null ? null : Formato.fecha(inicial),
                finalFecha == null ? null : Formato.fecha(finalFecha),
                filas, alertas, total.setScale(2, RoundingMode.HALF_UP),
                Formato.moneda(total));
    }

    private static boolean enRango(LocalDateTime fecha, LocalDateTime inicio,
            LocalDateTime fin) {
        return fecha != null && !fecha.isBefore(inicio) && fecha.isBefore(fin);
    }

    private static FilaReporte crearFila(String tipo, String nombre, String categoria,
            String unidad, int stockActual, int stockMinimo, BigDecimal valorUnitario) {
        BigDecimal valorTotal = valorUnitario.multiply(BigDecimal.valueOf(stockActual))
                .setScale(2, RoundingMode.HALF_UP);
        return new FilaReporte(tipo, nombre, categoria, unidad, stockActual, stockMinimo,
                valorUnitario, valorTotal, stockActual <= stockMinimo,
                Formato.moneda(valorUnitario), Formato.moneda(valorTotal));
    }

    /** Lista productos activos e insumos en alerta para el dashboard. */
    @Transactional(readOnly = true)
    public List<ProductoAlerta> listarAlertas() {
        List<ProductoAlerta> alertas = new ArrayList<>();
        for (Producto p : productoRepositorio.findAllByOrderByNombreAsc()) {
            if (p.isActivo() && p.isStockBajo()) {
                alertas.add(new ProductoAlerta("Producto", p.getNombre(), p.getStockActual(),
                        p.getStockMinimo()));
            }
        }
        for (Insumo i : insumoRepositorio.findAllByOrderByNombreAsc()) {
            if (i.isActivo() && i.isStockBajo()) {
                alertas.add(new ProductoAlerta("Insumo", i.getNombre(), i.getStockActual(),
                        i.getStockMinimo()));
            }
        }
        return alertas;
    }

    /** Obtiene el catálogo público con filtros y el teléfono de contacto. */
    @Transactional(readOnly = true)
    public CatalogoVista catalogo(String q, String categoria) {
        List<Producto> activos = productoRepositorio.findByActivoTrueOrderByNombreAsc();
        String texto = q == null ? "" : q.trim().toLowerCase();
        List<String> categorias = activos.stream().map(Producto::getCategoria)
                .filter(c -> c != null && !c.isBlank()).distinct().sorted().toList();
        List<Producto> filtrados = activos.stream()
                .filter(p -> categoria == null || categoria.isBlank()
                        || categoria.equalsIgnoreCase(p.getCategoria()))
                .filter(p -> texto.isEmpty() || contiene(p.getNombre(), texto)
                        || contiene(p.getCategoria(), texto))
                .toList();
        return new CatalogoVista(filtrados, categorias,
                ConfiguracionNegocio.telefonoWhatsApp());
    }

    /** Lista productos activos para formularios internos de pedidos. */
    @Transactional(readOnly = true)
    public List<Producto> productosActivos() {
        return productoRepositorio.findByActivoTrueOrderByNombreAsc();
    }

    /** Construye filas tabulares para exportar el reporte a XLSX. */
    public List<List<String>> filasXlsx(ReporteInventario reporte) {
        List<List<String>> filas = new ArrayList<>();
        for (FilaReporte fila : reporte.filas()) {
            filas.add(List.of(fila.tipo(), fila.nombre(), fila.categoria(), fila.unidad(),
                    String.valueOf(fila.stockActual()), String.valueOf(fila.stockMinimo()),
                    fila.valorUnitarioTexto(), fila.valorTotalTexto(),
                    fila.alerta() ? "Sí" : "No"));
        }
        return filas;
    }

    /** Encabezados del archivo XLSX de inventario. */
    public List<String> encabezadosXlsx() {
        return List.of("Tipo", "Nombre", "Categoría", "Unidad", "Stock actual",
                "Stock mínimo", "Valor unitario", "Valor total", "Alerta");
    }
}
