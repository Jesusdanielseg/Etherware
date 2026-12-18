package com.etherware.springboot.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.util.List;

/**
 * Cuerpos de solicitud utilizados por los controladores REST. Se agrupan en una
 * clase contenedora para mantener el contrato de la API en un solo lugar.
 */
public final class Peticiones {

    private Peticiones() {
    }

    public record Login(
            @NotBlank(message = "El correo electrónico es obligatorio.")
            @Email(message = "El correo electrónico no tiene un formato válido.")
            String email,
            @NotBlank(message = "La contraseña es obligatoria.")
            String password) {
    }

    public record UsuarioGuardar(
            Integer idUsuario, Integer idRol, String nombre, String email, String password, Boolean activo) {
    }

    public record EstadoPeticion(Boolean activo) {
    }

    public record ProductoGuardar(
            Integer idProducto, String nombre, String categoria, String unidad,
            BigDecimal precio, Integer stockMinimo, String imagenUrl, Boolean activo) {
    }

    public record InsumoGuardar(
            Integer idInsumo, String nombre, String categoria, String unidad,
            BigDecimal costoUnitario, Integer stockMinimo, Boolean activo) {
    }

    public record MovimientoPeticion(
            Integer idProducto, Integer idInsumo, String tipoMovimiento, Integer cantidad, String nota) {
    }

    public record LeadGuardar(
            Integer idLead, String nombre, String telefono, String origen,
            String zona, String temperatura, String estado) {
    }

    public record LeadContacto(Integer idLead, String mensaje) {
    }

    public record ItemPedido(Integer idProducto, Integer cantidad) {
    }

    public record PedidoGuardar(
            Integer idCliente, String nuevoNombre, String nuevoTelefono, String nuevoEmail,
            String direccionEntrega, List<ItemPedido> items, String metodoPago, String referencia,
            String nota) {
    }

    public record ValidarPago(
            Integer idPedido, String decision, String observacion, String referencia) {
    }

    public record Asignar(Integer idPedido, Integer idRepartidor) {
    }

    public record RutaGuardar(Integer idRepartidor, String nombre, String fecha) {
    }

    public record RutaEntregas(Integer idRuta, List<Integer> idEntregas) {
    }

    public record OrdenItem(Integer idEntrega, Integer orden) {
    }

    public record RutaOrden(Integer idRuta, List<OrdenItem> orden) {
    }

    public record IniciarEntrega(Integer idEntrega) {
    }

    public record ConfirmarEntrega(Integer idEntrega, String nombreRecibe, String nota) {
    }

    public record NovedadEntrega(Integer idEntrega, String tipoNovedad, String novedad) {
    }
}
