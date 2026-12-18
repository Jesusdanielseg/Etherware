<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="tituloPagina" value="Carrito" scope="request"/>
<c:set var="seccionActiva" value="carrito" scope="request"/>
<%@ include file="/WEB-INF/views/comun/publico-header.jspf" %>

<div class="ew-pagina-cabecera">
    <div>
        <p class="ew-eyebrow">Tu pedido</p>
        <h1>Carrito de compras</h1>
        <p class="ew-texto-suave">Revisa cantidades y productos antes de continuar al checkout.</p>
    </div>
    <a class="ew-btn ew-btn-outline" href="${ctx}/catalogo">Seguir comprando</a>
</div>

<c:choose>
    <c:when test="${empty itemsCarrito}">
        <div class="ew-vacio">
            <h3>Tu carrito está vacío</h3>
            <p>Agrega algunos postres del catálogo para empezar tu pedido.</p>
            <a class="ew-btn ew-btn-primary" href="${ctx}/catalogo">Ir al catálogo</a>
        </div>
    </c:when>
    <c:otherwise>
        <div class="ew-carrito-layout">
            <section class="ew-card" aria-label="Productos del carrito">
                <div class="ew-table-wrap">
                    <table class="ew-table">
                        <thead>
                        <tr>
                            <th>Producto</th>
                            <th>Precio unitario</th>
                            <th>Cantidad</th>
                            <th>Subtotal</th>
                            <th><span class="ew-sr-only">Acciones</span></th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="item" items="${itemsCarrito}">
                            <tr>
                                <td>
                                    <strong><c:out value="${item.producto.nombre}"/></strong>
                                    <small class="ew-bloque"><c:out value="${item.producto.unidad}"/>
                                        · Stock: <c:out value="${item.producto.stockActual}"/></small>
                                </td>
                                <td><c:out value="${item.producto.precioTexto}"/></td>
                                <td>
                                    <form class="ew-form-cantidad" method="post" action="${ctx}/carrito">
                                        <input type="hidden" name="accion" value="actualizar">
                                        <input type="hidden" name="idProducto" value="${item.producto.idProducto}">
                                        <label class="ew-sr-only"
                                               for="cant_${item.producto.idProducto}">Cantidad</label>
                                        <input id="cant_${item.producto.idProducto}" type="number"
                                               name="cantidad" value="${item.cantidad}" min="1"
                                               max="${item.producto.stockActual}" step="1" required>
                                        <button class="ew-btn ew-btn-outline ew-btn-sm" type="submit">
                                            Actualizar
                                        </button>
                                    </form>
                                </td>
                                <td>
                                    <strong>$ <fmt:formatNumber value="${item.subtotal}"
                                        minFractionDigits="2" maxFractionDigits="2"/></strong>
                                </td>
                                <td>
                                    <form method="post" action="${ctx}/carrito"
                                          data-confirm="¿Quitar este producto del carrito?">
                                        <input type="hidden" name="accion" value="eliminar">
                                        <input type="hidden" name="idProducto"
                                               value="${item.producto.idProducto}">
                                        <button class="ew-btn ew-btn-peligro ew-btn-sm" type="submit">
                                            Quitar
                                        </button>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </section>

            <aside class="ew-card ew-resumen-carrito">
                <h2>Resumen</h2>
                <dl class="ew-lista-resumen">
                    <div>
                        <dt>Unidades</dt>
                        <dd><c:out value="${unidadesCarrito}"/></dd>
                    </div>
                    <div>
                        <dt>Total a pagar</dt>
                        <dd class="ew-total">
                            $ <fmt:formatNumber value="${totalCarrito}"
                                minFractionDigits="2" maxFractionDigits="2"/>
                        </dd>
                    </div>
                </dl>
                <p class="ew-texto-suave">
                    El pedido queda pendiente hasta que el negocio valide el pago de forma manual.
                </p>
                <a class="ew-btn ew-btn-primary ew-btn-bloque" href="${ctx}/checkout">
                    Continuar al checkout
                </a>
                <a class="ew-btn ew-btn-outline ew-btn-bloque" href="${ctx}/catalogo">
                    Agregar más productos
                </a>
            </aside>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/comun/publico-footer.jspf" %>
