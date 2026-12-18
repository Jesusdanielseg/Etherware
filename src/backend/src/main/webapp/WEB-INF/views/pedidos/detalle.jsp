<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tituloPagina" value="Pedido #${pedido.idPedido}"/>
<c:set var="seccionActiva" value="pedidos"/>
<%@ include file="/WEB-INF/views/comun/privado-header.jspf" %>

<div class="ew-page-head">
    <div>
        <p class="ew-eyebrow">Detalle de pedido</p>
        <h1>Pedido #<c:out value="${pedido.idPedido}"/></h1>
        <p class="ew-texto-suave">Creado el <c:out value="${pedido.fechaCreacionTexto}"/> por <c:out value="${pedido.nombreUsuario}"/>.</p>
    </div>
    <div class="ew-acciones">
        <a class="ew-btn ew-btn-outline" href="${ctx}/pedidos">← Volver a pedidos</a>
    </div>
</div>

<div class="ew-detalle-grid">
    <section class="ew-card">
        <h2>Cliente y entrega</h2>
        <dl class="ew-datos">
            <div><dt>Cliente</dt><dd><c:out value="${pedido.nombreCliente}"/></dd></div>
            <div><dt>Teléfono</dt><dd><c:out value="${pedido.telefonoCliente}"/></dd></div>
            <div><dt>Dirección</dt><dd><c:out value="${pedido.direccionEntrega}"/></dd></div>
            <div><dt>Estado del pago</dt><dd><span class="ew-badge ew-badge-${pedido.estadoPago}"><c:out value="${pedido.estadoPagoTexto}"/></span></dd></div>
            <div><dt>Estado de entrega</dt><dd><span class="ew-badge ew-badge-${pedido.estadoEntrega}"><c:out value="${pedido.estadoEntregaTexto}"/></span></dd></div>
            <div><dt>Total</dt><dd><strong><c:out value="${pedido.totalTexto}"/></strong></dd></div>
        </dl>
        <c:if test="${not empty pedido.enlaceWhatsapp}">
            <a class="ew-btn ew-btn-outline ew-btn-sm" href="<c:out value='${pedido.enlaceWhatsapp}'/>" target="_blank" rel="noopener">Abrir conversación de WhatsApp</a>
        </c:if>
    </section>

    <section class="ew-card">
        <h2>Pago</h2>
        <c:choose>
            <c:when test="${empty pago}">
                <p class="ew-texto-suave">Este pedido no tiene un pago registrado.</p>
            </c:when>
            <c:otherwise>
                <dl class="ew-datos">
                    <div><dt>Método</dt><dd><c:out value="${pago.metodo}"/></dd></div>
                    <div><dt>Monto</dt><dd><c:out value="${pago.montoTexto}"/></dd></div>
                    <div><dt>Estado</dt><dd><span class="ew-badge ew-badge-${pago.estado}"><c:out value="${pago.estadoTexto}"/></span></dd></div>
                    <div><dt>Referencia</dt><dd><c:out value="${empty pago.referenciaComprobante ? 'Sin referencia' : pago.referenciaComprobante}"/></dd></div>
                    <div><dt>Validado por</dt><dd><c:out value="${empty pago.nombreUsuarioValida ? 'Sin validar' : pago.nombreUsuarioValida}"/></dd></div>
                    <div><dt>Fecha de validación</dt><dd><c:out value="${pago.fechaValidacionTexto}"/></dd></div>
                    <c:if test="${not empty pago.observacion}">
                        <div><dt>Observación</dt><dd><c:out value="${pago.observacion}"/></dd></div>
                    </c:if>
                </dl>
            </c:otherwise>
        </c:choose>
    </section>
</div>

<section class="ew-card">
    <h2>Productos del pedido</h2>
    <div class="ew-table-wrap">
        <table class="ew-table">
            <thead>
                <tr>
                    <th>Producto</th>
                    <th class="ew-numero">Cantidad</th>
                    <th class="ew-numero">Precio unitario</th>
                    <th class="ew-numero">Subtotal</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="d" items="${detalles}">
                    <tr>
                        <td><c:out value="${d.nombreProducto}"/></td>
                        <td class="ew-numero"><c:out value="${d.cantidad}"/></td>
                        <td class="ew-numero"><c:out value="${d.precioUnitarioTexto}"/></td>
                        <td class="ew-numero"><c:out value="${d.subtotalTexto}"/></td>
                    </tr>
                </c:forEach>
            </tbody>
            <tfoot>
                <tr>
                    <th colspan="3" class="ew-numero">Total del pedido</th>
                    <th class="ew-numero"><c:out value="${pedido.totalTexto}"/></th>
                </tr>
            </tfoot>
        </table>
    </div>
</section>

<c:if test="${puedeValidarPago && pedido.estadoPago == 'PENDIENTE'}">
    <section class="ew-card">
        <h2>Validación manual del pago</h2>
        <p class="ew-texto-suave">Confirma el comprobante recibido por WhatsApp antes de aprobar. Aprobar descuenta el stock del inventario; rechazar exige una observación y cancela el pedido.</p>
        <div class="ew-validacion-grid">
            <form method="post" action="${ctx}/pedidos/validar-pago" class="ew-form ew-card-borde">
                <input type="hidden" name="idPedido" value="${pedido.idPedido}">
                <input type="hidden" name="decision" value="aprobar">
                <h3>Aprobar pago</h3>
                <div class="ew-field">
                    <label for="referenciaAprobar">Referencia o comprobante (opcional)</label>
                    <input id="referenciaAprobar" name="referencia" type="text" maxlength="100" placeholder="Ej. NEQUI-45821">
                </div>
                <button type="submit" class="ew-btn ew-btn-primary ew-btn-bloque" data-confirm="¿Aprobar el pago y descontar el stock del pedido?">Aprobar pago</button>
            </form>
            <form method="post" action="${ctx}/pedidos/validar-pago" class="ew-form ew-card-borde">
                <input type="hidden" name="idPedido" value="${pedido.idPedido}">
                <input type="hidden" name="decision" value="rechazar">
                <h3>Rechazar pago</h3>
                <div class="ew-field">
                    <label for="observacionRechazo">Observación (obligatoria)</label>
                    <textarea id="observacionRechazo" name="observacion" maxlength="500" required placeholder="Motivo por el cual no se valida el pago"></textarea>
                </div>
                <button type="submit" class="ew-btn ew-btn-peligro ew-btn-bloque" data-confirm="¿Rechazar el pago y cancelar el pedido?">Rechazar pago</button>
            </form>
        </div>
    </section>
</c:if>

<section class="ew-card">
    <h2>Entrega y repartidor</h2>
    <c:choose>
        <c:when test="${not empty entrega}">
            <dl class="ew-datos">
                <div><dt>Estado de la entrega</dt><dd><span class="ew-badge ew-badge-${entrega.estado}"><c:out value="${entrega.estadoTexto}"/></span></dd></div>
                <div><dt>Repartidor</dt><dd><c:out value="${entrega.nombreRepartidor}"/></dd></div>
                <div><dt>Fecha de asignación</dt><dd><c:out value="${entrega.fechaAsignacionTexto}"/></dd></div>
                <c:if test="${not empty entrega.nombreRuta}">
                    <div>
                        <dt>Ruta</dt>
                        <dd>
                            <c:choose>
                                <c:when test="${not empty entrega.idRuta}">
                                    <a href="${ctx}/pedidos/rutas/ver?id=${entrega.idRuta}"><c:out value="${entrega.nombreRuta}"/></a>
                                </c:when>
                                <c:otherwise><c:out value="${entrega.nombreRuta}"/></c:otherwise>
                            </c:choose>
                            <c:if test="${not empty entrega.ordenVisita}"> · Parada #<c:out value="${entrega.ordenVisita}"/></c:if>
                        </dd>
                    </div>
                </c:if>
                <c:if test="${not empty entrega.nombreRecibe}">
                    <div><dt>Recibido por</dt><dd><c:out value="${entrega.nombreRecibe}"/></dd></div>
                </c:if>
                <c:if test="${not empty entrega.notaConfirmacion}">
                    <div><dt>Nota de confirmación</dt><dd><c:out value="${entrega.notaConfirmacion}"/></dd></div>
                </c:if>
                <c:if test="${not empty entrega.novedad}">
                    <div><dt>Novedad</dt><dd><c:out value="${entrega.novedad}"/></dd></div>
                </c:if>
            </dl>
        </c:when>
        <c:otherwise>
            <c:choose>
                <c:when test="${puedeAsignar && pedido.estadoPago == 'VALIDADO' && pedido.estadoEntrega == 'EN_PREPARACION'}">
                    <p class="ew-texto-suave">El pago está validado y el pedido está en preparación. Asigna un repartidor para crear la entrega.</p>
                    <c:choose>
                        <c:when test="${empty repartidores}">
                            <div class="ew-alert ew-alert-info">No hay repartidores activos disponibles. Crea o activa un usuario con rol Repartidor.</div>
                        </c:when>
                        <c:otherwise>
                            <form method="post" action="${ctx}/pedidos/asignar" class="ew-form ew-form-inline">
                                <input type="hidden" name="idPedido" value="${pedido.idPedido}">
                                <div class="ew-field">
                                    <label for="idRepartidor">Repartidor</label>
                                    <select id="idRepartidor" name="idRepartidor" required>
                                        <option value="">Selecciona un repartidor</option>
                                        <c:forEach var="r" items="${repartidores}">
                                            <option value="${r.idUsuario}"><c:out value="${r.nombre}"/> · <c:out value="${r.email}"/></option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <button type="submit" class="ew-btn ew-btn-primary" data-confirm="¿Asignar este repartidor al pedido?">Asignar repartidor</button>
                            </form>
                        </c:otherwise>
                    </c:choose>
                </c:when>
                <c:otherwise>
                    <p class="ew-texto-suave">Aún no hay una entrega asignada. La asignación se habilita cuando el pago está validado y el pedido está en preparación.</p>
                </c:otherwise>
            </c:choose>
        </c:otherwise>
    </c:choose>
</section>

<%@ include file="/WEB-INF/views/comun/privado-footer.jspf" %>
