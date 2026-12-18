<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tituloPagina" value="Pedidos" scope="request"/>
<c:set var="seccionActiva" value="pedidos" scope="request"/>
<%@ include file="/WEB-INF/views/comun/privado-header.jspf" %>

<div class="ew-pagina-cabecera">
    <div>
        <p class="ew-eyebrow">Pedidos y entregas</p>
        <h1>Pedidos</h1>
        <p class="ew-texto-suave">
            Gestiona pedidos, validación manual de pagos, asignación de repartidores y rutas.
        </p>
    </div>
    <div class="ew-acciones">
        <c:if test="${usr.idRol == 1 || usr.idRol == 3}">
            <a class="ew-btn ew-btn-outline" href="${ctx}/pedidos/rutas">Rutas de reparto</a>
        </c:if>
        <a class="ew-btn ew-btn-primary" href="${ctx}/pedidos/nuevo">Nuevo pedido</a>
    </div>
</div>

<form class="ew-card ew-filtros" method="get" action="${ctx}/pedidos">
    <div class="ew-field">
        <label for="q">Buscar</label>
        <input id="q" type="search" name="q" maxlength="100"
               value="<c:out value='${q}'/>" placeholder="Pedido, cliente o teléfono">
    </div>
    <div class="ew-field">
        <label for="estadoPago">Estado de pago</label>
        <select id="estadoPago" name="estadoPago">
            <option value="">Todos</option>
            <option value="PENDIENTE" <c:if test="${estadoPagoSeleccionado == 'PENDIENTE'}">selected</c:if>>Pendiente</option>
            <option value="VALIDADO" <c:if test="${estadoPagoSeleccionado == 'VALIDADO'}">selected</c:if>>Validado</option>
            <option value="RECHAZADO" <c:if test="${estadoPagoSeleccionado == 'RECHAZADO'}">selected</c:if>>Rechazado</option>
        </select>
    </div>
    <div class="ew-field">
        <label for="estadoEntrega">Estado de entrega</label>
        <select id="estadoEntrega" name="estadoEntrega">
            <option value="">Todos</option>
            <option value="PENDIENTE" <c:if test="${estadoEntregaSeleccionado == 'PENDIENTE'}">selected</c:if>>Pendiente</option>
            <option value="EN_PREPARACION" <c:if test="${estadoEntregaSeleccionado == 'EN_PREPARACION'}">selected</c:if>>En preparación</option>
            <option value="ASIGNADA" <c:if test="${estadoEntregaSeleccionado == 'ASIGNADA'}">selected</c:if>>Asignada</option>
            <option value="EN_CAMINO" <c:if test="${estadoEntregaSeleccionado == 'EN_CAMINO'}">selected</c:if>>En camino</option>
            <option value="ENTREGADO" <c:if test="${estadoEntregaSeleccionado == 'ENTREGADO'}">selected</c:if>>Entregado</option>
            <option value="FALLIDO" <c:if test="${estadoEntregaSeleccionado == 'FALLIDO'}">selected</c:if>>Fallido</option>
            <option value="REPROGRAMADO" <c:if test="${estadoEntregaSeleccionado == 'REPROGRAMADO'}">selected</c:if>>Reprogramado</option>
            <option value="CANCELADO" <c:if test="${estadoEntregaSeleccionado == 'CANCELADO'}">selected</c:if>>Cancelado</option>
        </select>
    </div>
    <div class="ew-acciones">
        <button class="ew-btn ew-btn-primary" type="submit">Filtrar</button>
        <a class="ew-btn ew-btn-outline" href="${ctx}/pedidos">Limpiar</a>
    </div>
</form>

<section class="ew-card">
    <c:choose>
        <c:when test="${empty pedidos}">
            <p class="ew-texto-suave">No se encontraron pedidos con los filtros aplicados.</p>
        </c:when>
        <c:otherwise>
            <div class="ew-table-wrap">
                <table class="ew-table">
                    <thead>
                    <tr>
                        <th>Pedido</th>
                        <th>Cliente</th>
                        <th>Total</th>
                        <th>Pago</th>
                        <th>Entrega</th>
                        <th>Registrado por</th>
                        <th>Acciones</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="p" items="${pedidos}">
                        <tr>
                            <td>
                                <strong>#<c:out value="${p.idPedido}"/></strong>
                                <small class="ew-bloque"><c:out value="${p.fechaCreacionTexto}"/></small>
                            </td>
                            <td>
                                <strong><c:out value="${p.nombreCliente}"/></strong>
                                <small class="ew-bloque"><c:out value="${p.telefonoCliente}"/></small>
                            </td>
                            <td><strong><c:out value="${p.totalTexto}"/></strong></td>
                            <td>
                                <span class="ew-badge ${p.estadoPago == 'VALIDADO' ? 'ew-badge-ok' : (p.estadoPago == 'RECHAZADO' ? 'ew-badge-peligro' : 'ew-badge-aviso')}">
                                    <c:out value="${p.estadoPagoTexto}"/>
                                </span>
                            </td>
                            <td>
                                <span class="ew-badge ${p.estadoEntrega == 'ENTREGADO' ? 'ew-badge-ok' : (p.estadoEntrega == 'CANCELADO' || p.estadoEntrega == 'FALLIDO' ? 'ew-badge-peligro' : 'ew-badge-suave')}">
                                    <c:out value="${p.estadoEntregaTexto}"/>
                                </span>
                            </td>
                            <td><c:out value="${p.nombreUsuario}"/></td>
                            <td>
                                <a class="ew-btn ew-btn-outline ew-btn-sm"
                                   href="${ctx}/pedidos/ver?id=${p.idPedido}">Ver detalle</a>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</section>

<%@ include file="/WEB-INF/views/comun/privado-footer.jspf" %>
