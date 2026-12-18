<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="tituloPagina" value="Confirmación de pedido" scope="request"/>
<c:set var="seccionActiva" value="carrito" scope="request"/>
<%@ include file="/WEB-INF/views/comun/publico-header.jspf" %>

<section class="ew-confirmacion">
    <div class="ew-confirmacion-icono" aria-hidden="true">✓</div>
    <p class="ew-eyebrow">Pedido registrado</p>
    <h1>¡Gracias por tu compra, <c:out value="${pedido.nombreCliente}"/>!</h1>
    <p class="ew-texto-suave">
        Tu pedido <strong>#<c:out value="${pedido.idPedido}"/></strong> fue registrado el
        <c:out value="${pedido.fechaCreacionTexto}"/> con estado de pago
        <span class="ew-badge ew-badge-aviso"><c:out value="${pedido.estadoPagoTexto}"/></span>.
    </p>

    <div class="ew-confirmacion-grid">
        <div class="ew-card">
            <h2>Entrega</h2>
            <dl class="ew-datos">
                <div><dt>Cliente</dt><dd><c:out value="${pedido.nombreCliente}"/></dd></div>
                <div><dt>Teléfono</dt><dd><c:out value="${pedido.telefonoCliente}"/></dd></div>
                <div><dt>Dirección</dt><dd><c:out value="${pedido.direccionEntrega}"/></dd></div>
                <div><dt>Estado del pedido</dt>
                    <dd><span class="ew-badge"><c:out value="${pedido.estadoEntregaTexto}"/></span></dd>
                </div>
            </dl>
            <h2>Pago</h2>
            <dl class="ew-datos">
                <div><dt>Método</dt><dd><c:out value="${pago.metodo}"/></dd></div>
                <div><dt>Referencia</dt>
                    <dd><c:out value="${empty pago.referenciaComprobante ? 'Sin referencia' : pago.referenciaComprobante}"/></dd>
                </div>
                <div><dt>Estado</dt>
                    <dd><span class="ew-badge ew-badge-aviso"><c:out value="${pago.estadoTexto}"/></span></dd>
                </div>
                <div><dt>Total</dt><dd class="ew-total"><c:out value="${pedido.totalTexto}"/></dd></div>
            </dl>
        </div>

        <div class="ew-card">
            <h2>Productos</h2>
            <div class="ew-table-wrap">
                <table class="ew-table">
                    <thead>
                    <tr>
                        <th>Producto</th>
                        <th>Cant.</th>
                        <th>Subtotal</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="d" items="${detalles}">
                        <tr>
                            <td>
                                <strong><c:out value="${d.nombreProducto}"/></strong>
                                <small class="ew-bloque"><c:out value="${d.precioUnitarioTexto}"/> c/u</small>
                            </td>
                            <td><c:out value="${d.cantidad}"/></td>
                            <td><c:out value="${d.subtotalTexto}"/></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                    <tfoot>
                    <tr>
                        <td colspan="2"><strong>Total</strong></td>
                        <td><strong><c:out value="${pedido.totalTexto}"/></strong></td>
                    </tr>
                    </tfoot>
                </table>
            </div>
        </div>
    </div>

    <div class="ew-card ew-confirmacion-whatsapp">
        <h2>Confirma tu pedido por WhatsApp</h2>
        <p>
            Envía el mensaje con el resumen de tu pedido al negocio para coordinar el pago.
            Cuando el pago sea validado, tu pedido pasará a preparación.
        </p>
        <div class="ew-acciones">
            <a class="ew-btn ew-btn-primary" href="<c:out value='${pedido.enlaceWhatsapp}'/>"
               target="_blank" rel="noopener">
                Abrir WhatsApp
            </a>
            <a class="ew-btn ew-btn-outline" href="${ctx}/catalogo">Volver al catálogo</a>
        </div>
        <p class="ew-texto-suave">
            Teléfono de atención: <c:out value="${telefonoNegocio}"/>
        </p>
    </div>
</section>

<%@ include file="/WEB-INF/views/comun/publico-footer.jspf" %>
