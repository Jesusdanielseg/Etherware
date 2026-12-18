<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tituloPagina" value="Mis entregas"/>
<c:set var="seccionActiva" value="repartidor"/>
<%@ include file="/WEB-INF/views/comun/privado-header.jspf" %>

<div class="ew-page-head">
    <div>
        <p class="ew-eyebrow">Repartidor</p>
        <h1>Mis entregas</h1>
        <p class="ew-texto-suave">Consulta tus entregas asignadas y registra cada avance.</p>
    </div>
</div>

<c:choose>
    <c:when test="${empty entregas}">
        <div class="ew-card ew-vacio">
            <h2>Sin entregas asignadas</h2>
            <p>Cuando el coordinador te asigne un pedido, aparecerá aquí para gestionar la entrega.</p>
        </div>
    </c:when>
    <c:otherwise>
        <div class="ew-entregas-grid">
            <c:forEach var="e" items="${entregas}">
                <article class="ew-card ew-entrega-card">
                    <header class="ew-entrega-head">
                        <div>
                            <p class="ew-eyebrow">Entrega #<c:out value="${e.idEntrega}"/> · Pedido #<c:out value="${e.idPedido}"/></p>
                            <h2><c:out value="${e.nombreCliente}"/></h2>
                        </div>
                        <span class="ew-badge ew-badge-${e.estado}"><c:out value="${e.estadoTexto}"/></span>
                    </header>

                    <dl class="ew-datos">
                        <div><dt>Teléfono</dt><dd><c:out value="${e.telefonoCliente}"/></dd></div>
                        <div><dt>Dirección</dt><dd><c:out value="${e.direccionEntrega}"/></dd></div>
                        <div><dt>Total del pedido</dt><dd><strong><c:out value="${e.totalPedidoTexto}"/></strong></dd></div>
                        <div><dt>Asignada</dt><dd><c:out value="${e.fechaAsignacionTexto}"/></dd></div>
                        <c:if test="${not empty e.nombreRuta}">
                            <div>
                                <dt>Ruta</dt>
                                <dd>
                                    <c:out value="${e.nombreRuta}"/>
                                    <c:if test="${not empty e.ordenVisita}"> · Parada #<c:out value="${e.ordenVisita}"/></c:if>
                                </dd>
                            </div>
                        </c:if>
                        <c:if test="${not empty e.nombreRecibe}">
                            <div><dt>Recibido por</dt><dd><c:out value="${e.nombreRecibe}"/></dd></div>
                        </c:if>
                        <c:if test="${not empty e.notaConfirmacion}">
                            <div><dt>Nota</dt><dd><c:out value="${e.notaConfirmacion}"/></dd></div>
                        </c:if>
                        <c:if test="${not empty e.novedad}">
                            <div><dt>Novedad</dt><dd><c:out value="${e.novedad}"/></dd></div>
                        </c:if>
                    </dl>

                    <c:choose>
                        <c:when test="${e.estado == 'ASIGNADA'}">
                            <form method="post" action="${ctx}/repartidor/iniciar" class="ew-form">
                                <input type="hidden" name="idEntrega" value="${e.idEntrega}">
                                <button type="submit" class="ew-btn ew-btn-primary ew-btn-bloque" data-confirm="¿Iniciar el camino para esta entrega?">Iniciar entrega (en camino)</button>
                            </form>
                        </c:when>
                        <c:when test="${e.estado == 'EN_CAMINO'}">
                            <div class="ew-entrega-acciones">
                                <form method="post" action="${ctx}/repartidor/confirmar" class="ew-form ew-card-borde">
                                    <input type="hidden" name="idEntrega" value="${e.idEntrega}">
                                    <h3>Confirmar entrega</h3>
                                    <div class="ew-field">
                                        <label for="recibe_${e.idEntrega}">Nombre de quien recibe</label>
                                        <input id="recibe_${e.idEntrega}" name="nombreRecibe" type="text" maxlength="100" required placeholder="Nombre completo">
                                    </div>
                                    <div class="ew-field">
                                        <label for="nota_${e.idEntrega}">Nota (opcional)</label>
                                        <textarea id="nota_${e.idEntrega}" name="nota" maxlength="500" placeholder="Observaciones de la entrega"></textarea>
                                    </div>
                                    <button type="submit" class="ew-btn ew-btn-primary ew-btn-bloque" data-confirm="¿Confirmar que la entrega fue realizada?">Confirmar entrega</button>
                                </form>

                                <form method="post" action="${ctx}/repartidor/novedad" class="ew-form ew-card-borde">
                                    <input type="hidden" name="idEntrega" value="${e.idEntrega}">
                                    <h3>Reportar novedad</h3>
                                    <div class="ew-field">
                                        <label for="tipoNovedad_${e.idEntrega}">Tipo de novedad</label>
                                        <select id="tipoNovedad_${e.idEntrega}" name="tipoNovedad" required>
                                            <option value="REPROGRAMADO">Reprogramada</option>
                                            <option value="FALLIDO">Fallida</option>
                                        </select>
                                    </div>
                                    <div class="ew-field">
                                        <label for="novedad_${e.idEntrega}">Descripción de la novedad</label>
                                        <textarea id="novedad_${e.idEntrega}" name="novedad" maxlength="500" required placeholder="Explica qué ocurrió con la entrega"></textarea>
                                    </div>
                                    <button type="submit" class="ew-btn ew-btn-peligro ew-btn-bloque" data-confirm="¿Reportar la novedad de esta entrega?">Reportar novedad</button>
                                </form>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <p class="ew-texto-suave ew-mb-0">Esta entrega no tiene acciones pendientes.</p>
                        </c:otherwise>
                    </c:choose>
                </article>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/comun/privado-footer.jspf" %>
