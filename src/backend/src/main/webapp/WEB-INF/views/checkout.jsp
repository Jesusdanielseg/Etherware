<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="tituloPagina" value="Checkout" scope="request"/>
<c:set var="seccionActiva" value="carrito" scope="request"/>
<%@ include file="/WEB-INF/views/comun/publico-header.jspf" %>

<div class="ew-pagina-cabecera">
    <div>
        <p class="ew-eyebrow">Último paso</p>
        <h1>Datos de entrega y pago</h1>
        <p class="ew-texto-suave">Completa tus datos para registrar el pedido y enviarlo por WhatsApp.</p>
    </div>
    <a class="ew-btn ew-btn-outline" href="${ctx}/carrito">Volver al carrito</a>
</div>

<div class="ew-checkout-layout">
    <section class="ew-card">
        <h2>Información de entrega</h2>
        <form method="post" action="${ctx}/checkout" class="ew-form">
            <div class="ew-grid ew-grid-2">
                <div class="ew-field">
                    <label for="nombre">Nombre completo *</label>
                    <input id="nombre" name="nombre" type="text" maxlength="120" required
                           autocomplete="name" placeholder="Ej. Laura Gómez">
                </div>
                <div class="ew-field">
                    <label for="telefono">Teléfono / WhatsApp *</label>
                    <input id="telefono" name="telefono" type="tel" maxlength="20" required
                           autocomplete="tel" placeholder="Ej. 3001234567">
                </div>
                <div class="ew-field">
                    <label for="email">Correo electrónico (opcional)</label>
                    <input id="email" name="email" type="email" maxlength="120"
                           autocomplete="email" placeholder="correo@ejemplo.com">
                </div>
                <div class="ew-field">
                    <label for="direccion">Dirección de entrega *</label>
                    <input id="direccion" name="direccion" type="text" maxlength="255" required
                           autocomplete="street-address" placeholder="Calle, número, barrio y ciudad">
                </div>
            </div>

            <h2>Método de pago</h2>
            <div class="ew-grid ew-grid-2">
                <div class="ew-field">
                    <label for="metodoPago">¿Cómo pagarás? *</label>
                    <select id="metodoPago" name="metodoPago" required>
                        <option value="TRANSFERENCIA">Transferencia bancaria</option>
                        <option value="NEQUI">Nequi</option>
                        <option value="EFECTIVO">Efectivo contra entrega</option>
                        <option value="DAVIPLATA">Daviplata</option>
                    </select>
                </div>
                <div class="ew-field">
                    <label for="referencia">Referencia o comprobante (opcional)</label>
                    <input id="referencia" name="referencia" type="text" maxlength="100"
                           placeholder="Número de comprobante o último dígito">
                </div>
            </div>
            <p class="ew-nota">
                El pago no se cobra automáticamente en la web. Un vendedor revisará el comprobante
                por WhatsApp y lo validará manualmente antes de preparar tu pedido.
            </p>
            <button class="ew-btn ew-btn-primary ew-btn-bloque" type="submit">
                Registrar pedido y continuar a WhatsApp
            </button>
        </form>
    </section>

    <aside class="ew-card ew-resumen-carrito">
        <h2>Tu pedido</h2>
        <ul class="ew-lista-items">
            <c:forEach var="item" items="${itemsCarrito}">
                <li>
                    <span>
                        <strong><c:out value="${item.producto.nombre}"/></strong>
                        <small><c:out value="${item.cantidad}"/> × <c:out value="${item.producto.precioTexto}"/></small>
                    </span>
                    <span>$ <fmt:formatNumber value="${item.subtotal}"
                        minFractionDigits="2" maxFractionDigits="2"/></span>
                </li>
            </c:forEach>
        </ul>
        <dl class="ew-lista-resumen">
            <div>
                <dt>Total a pagar</dt>
                <dd class="ew-total">
                    $ <fmt:formatNumber value="${totalCarrito}"
                        minFractionDigits="2" maxFractionDigits="2"/>
                </dd>
            </div>
        </dl>
        <p class="ew-texto-suave">
            Al registrar el pedido se crea una pre-orden pendiente de validación.
        </p>
    </aside>
</div>

<%@ include file="/WEB-INF/views/comun/publico-footer.jspf" %>
