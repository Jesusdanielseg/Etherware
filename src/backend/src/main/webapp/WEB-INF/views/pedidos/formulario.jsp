<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tituloPagina" value="Nuevo pedido" scope="request"/>
<c:set var="seccionActiva" value="pedidos" scope="request"/>
<%@ include file="/WEB-INF/views/comun/privado-header.jspf" %>

<div class="ew-pagina-cabecera">
    <div>
        <p class="ew-eyebrow">Pedidos y entregas</p>
        <h1>Registrar pedido</h1>
        <p class="ew-texto-suave">
            El pedido queda pendiente de pago y no descuenta stock hasta que un vendedor o
            administrador valide el pago.
        </p>
    </div>
    <a class="ew-btn ew-btn-outline" href="${ctx}/pedidos">Volver a pedidos</a>
</div>

<form method="post" action="${ctx}/pedidos/crear" class="ew-form" id="formPedido">
    <section class="ew-card">
        <h2>Cliente y entrega</h2>
        <div class="ew-grid ew-grid-2">
            <div class="ew-field">
                <label for="idCliente">Cliente registrado</label>
                <select id="idCliente" name="idCliente">
                    <option value="" selected>Registrar cliente nuevo</option>
                    <c:forEach var="c" items="${clientes}">
                        <option value="${c.idCliente}">
                            <c:out value="${c.nombre}"/> · <c:out value="${c.telefono}"/>
                        </option>
                    </c:forEach>
                </select>
                <small class="ew-ayuda">
                    Si el cliente ya existe, selecciónalo para no duplicar su teléfono.
                </small>
            </div>
            <div class="ew-field" id="bloqueDireccionExistente" hidden>
                <label for="direccionEntrega">Dirección de entrega (opcional)</label>
                <input id="direccionEntrega" name="direccionEntrega" type="text" maxlength="255"
                       placeholder="Dejar vacío para usar la dirección del cliente">
                <small class="ew-ayuda">Puedes sobrescribir la dirección solo para este pedido.</small>
            </div>
        </div>

        <div id="bloqueClienteNuevo" class="ew-grid ew-grid-2">
            <div class="ew-field">
                <label for="nuevoNombre">Nombre del cliente *</label>
                <input id="nuevoNombre" name="nuevoNombre" type="text" maxlength="100"
                       data-requerido-nuevo required>
            </div>
            <div class="ew-field">
                <label for="nuevoTelefono">Teléfono / WhatsApp *</label>
                <input id="nuevoTelefono" name="nuevoTelefono" type="tel" maxlength="20"
                       data-requerido-nuevo required placeholder="Ej. 3001234567">
            </div>
            <div class="ew-field">
                <label for="nuevoDireccion">Dirección de entrega *</label>
                <input id="nuevoDireccion" name="nuevoDireccion" type="text" maxlength="255"
                       data-requerido-nuevo required>
            </div>
            <div class="ew-field">
                <label for="nuevoEmail">Correo electrónico (opcional)</label>
                <input id="nuevoEmail" name="nuevoEmail" type="email" maxlength="120">
            </div>
        </div>
    </section>

    <section class="ew-card">
        <div class="ew-seccion-cabecera">
            <div>
                <h2>Productos del pedido</h2>
                <p class="ew-texto-suave">Valida disponibilidad contra el stock actual al registrar.</p>
            </div>
            <button class="ew-btn ew-btn-outline ew-btn-sm" type="button" id="btnAgregarProducto">
                + Agregar producto
            </button>
        </div>
        <div id="filasProductos" class="ew-filas-productos">
            <div class="ew-fila-producto">
                <div class="ew-field">
                    <label>Producto</label>
                    <select name="idProducto" required>
                        <option value="">Selecciona un producto</option>
                        <c:forEach var="p" items="${productos}">
                            <option value="${p.idProducto}">
                                <c:out value="${p.nombre}"/> · Stock <c:out value="${p.stockActual}"/>
                                · <c:out value="${p.precioTexto}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="ew-field ew-field-cantidad">
                    <label>Cantidad</label>
                    <input name="cantidad" type="number" min="1" step="1" value="1" required>
                </div>
                <button class="ew-btn ew-btn-peligro ew-btn-sm ew-btn-quitar-fila" type="button"
                        aria-label="Quitar producto">Quitar</button>
            </div>
        </div>
        <p class="ew-ayuda">No repitas un producto en dos filas del mismo pedido.</p>
    </section>

    <section class="ew-card">
        <h2>Pago</h2>
        <div class="ew-grid ew-grid-2">
            <div class="ew-field">
                <label for="metodoPago">Método de pago *</label>
                <select id="metodoPago" name="metodoPago" required>
                    <option value="TRANSFERENCIA">Transferencia bancaria</option>
                    <option value="NEQUI">Nequi</option>
                    <option value="EFECTIVO">Efectivo</option>
                    <option value="DAVIPLATA">Daviplata</option>
                </select>
            </div>
            <div class="ew-field">
                <label for="referencia">Referencia o comprobante (opcional)</label>
                <input id="referencia" name="referencia" type="text" maxlength="100">
            </div>
        </div>
        <div class="ew-acciones">
            <button class="ew-btn ew-btn-primary" type="submit">Registrar pedido</button>
            <a class="ew-btn ew-btn-outline" href="${ctx}/pedidos">Cancelar</a>
        </div>
    </section>
</form>

<template id="plantillaFilaProducto">
    <div class="ew-fila-producto">
        <div class="ew-field">
            <label>Producto</label>
            <select name="idProducto" required>
                <option value="">Selecciona un producto</option>
                <c:forEach var="p" items="${productos}">
                    <option value="${p.idProducto}">
                        <c:out value="${p.nombre}"/> · Stock <c:out value="${p.stockActual}"/>
                        · <c:out value="${p.precioTexto}"/>
                    </option>
                </c:forEach>
            </select>
        </div>
        <div class="ew-field ew-field-cantidad">
            <label>Cantidad</label>
            <input name="cantidad" type="number" min="1" step="1" value="1" required>
        </div>
        <button class="ew-btn ew-btn-peligro ew-btn-sm ew-btn-quitar-fila" type="button"
                aria-label="Quitar producto">Quitar</button>
    </div>
</template>

<%@ include file="/WEB-INF/views/comun/privado-footer.jspf" %>
