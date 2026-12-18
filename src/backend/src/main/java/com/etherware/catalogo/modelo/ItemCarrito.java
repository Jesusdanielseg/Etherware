package com.etherware.catalogo.modelo;

import com.etherware.inventario.modelo.Producto;
import java.math.BigDecimal;

/**
 * Producto agregado al carrito de compras público con su cantidad y subtotal.
 */
public class ItemCarrito {

    private Producto producto;
    private int cantidad;

    public ItemCarrito() {
    }

    public ItemCarrito(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
    }

    /**
     * Subtotal calculado con el precio actual del producto.
     */
    public BigDecimal getSubtotal() {
        return producto.getPrecio() == null ? BigDecimal.ZERO
                : producto.getPrecio().multiply(BigDecimal.valueOf(cantidad));
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }
}
