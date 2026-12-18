<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tituloPagina" value="Dashboard" scope="request"/>
<c:set var="seccionActiva" value="dashboard" scope="request"/>
<%@ include file="/WEB-INF/views/comun/privado-header.jspf" %>

<div class="ew-pagina-cabecera">
    <div>
        <p class="ew-eyebrow">Administración General</p>
        <h1>Tablero de control</h1>
        <p class="ew-texto-suave">
            Resumen generado el <c:out value="${resumen.fechaGeneracionTexto}"/>.
            <c:if test="${not empty resumen.desdeTexto || not empty resumen.hastaTexto}">
                Periodo: <c:out value="${empty resumen.desdeTexto ? 'Inicio' : resumen.desdeTexto}"/>
                al <c:out value="${empty resumen.hastaTexto ? 'Hoy' : resumen.hastaTexto}"/>.
            </c:if>
        </p>
    </div>
    <form class="ew-filtros-inline" method="get" action="${ctx}/dashboard">
        <div class="ew-field ew-field-inline">
            <label for="desde">Desde</label>
            <input id="desde" type="date" name="desde" value="<c:out value='${desde}'/>">
        </div>
        <div class="ew-field ew-field-inline">
            <label for="hasta">Hasta</label>
            <input id="hasta" type="date" name="hasta" value="<c:out value='${hasta}'/>">
        </div>
        <button class="ew-btn ew-btn-primary" type="submit">Filtrar</button>
        <a class="ew-btn ew-btn-outline" href="${ctx}/dashboard">Limpiar</a>
    </form>
</div>

<div class="ew-kpi-grid">
    <article class="ew-kpi-card">
        <span class="ew-kpi-etiqueta">Ventas confirmadas</span>
        <strong class="ew-kpi-valor"><c:out value="${resumen.totalVentasTexto}"/></strong>
        <small>Pedidos con pago validado</small>
    </article>
    <article class="ew-kpi-card">
        <span class="ew-kpi-etiqueta">Pedidos totales</span>
        <strong class="ew-kpi-valor"><c:out value="${resumen.totalPedidos}"/></strong>
        <small>En el periodo consultado</small>
    </article>
    <article class="ew-kpi-card">
        <span class="ew-kpi-etiqueta">Pendientes de pago</span>
        <strong class="ew-kpi-valor"><c:out value="${resumen.pedidosPendientesPago}"/></strong>
        <small>Requieren validación manual</small>
    </article>
    <article class="ew-kpi-card">
        <span class="ew-kpi-etiqueta">Pedidos entregados</span>
        <strong class="ew-kpi-valor"><c:out value="${resumen.pedidosEntregados}"/></strong>
        <small>Entregas confirmadas</small>
    </article>
    <article class="ew-kpi-card">
        <span class="ew-kpi-etiqueta">Leads en CRM</span>
        <strong class="ew-kpi-valor"><c:out value="${resumen.totalLeads}"/></strong>
        <small>Oportunidades registradas</small>
    </article>
    <article class="ew-kpi-card ew-kpi-alerta">
        <span class="ew-kpi-etiqueta">Alertas de inventario</span>
        <strong class="ew-kpi-valor"><c:out value="${resumen.totalAlertasInventario}"/></strong>
        <small>Productos o insumos bajo mínimo</small>
    </article>
</div>

<div class="ew-grid ew-grid-2">
    <section class="ew-card">
        <h2>Productos más vendidos</h2>
        <c:choose>
            <c:when test="${empty resumen.topProductos}">
                <p class="ew-texto-suave">Aún no hay ventas confirmadas en el periodo.</p>
            </c:when>
            <c:otherwise>
                <div class="ew-table-wrap">
                    <table class="ew-table">
                        <thead>
                        <tr><th>Producto</th><th>Cantidad</th><th>Valor vendido</th></tr>
                        </thead>
                        <tbody>
                        <c:forEach var="prod" items="${resumen.topProductos}">
                            <tr>
                                <td><c:out value="${prod.nombre}"/></td>
                                <td><c:out value="${prod.cantidad}"/></td>
                                <td><c:out value="${prod.valorTexto}"/></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="ew-card">
        <h2>Alertas de stock</h2>
        <c:choose>
            <c:when test="${empty resumen.alertasInventario}">
                <p class="ew-texto-suave">Todo el inventario está por encima del mínimo.</p>
            </c:when>
            <c:otherwise>
                <div class="ew-table-wrap">
                    <table class="ew-table">
                        <thead>
                        <tr><th>Tipo</th><th>Ítem</th><th>Actual</th><th>Mínimo</th></tr>
                        </thead>
                        <tbody>
                        <c:forEach var="alerta" items="${resumen.alertasInventario}">
                            <tr>
                                <td><span class="ew-badge"><c:out value="${alerta.tipo}"/></span></td>
                                <td><c:out value="${alerta.nombre}"/></td>
                                <td><strong class="ew-texto-peligro"><c:out value="${alerta.stockActual}"/></strong></td>
                                <td><c:out value="${alerta.stockMinimo}"/></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
        <a class="ew-btn ew-btn-outline ew-btn-sm" href="${ctx}/inventario/reporte">Ver reporte de inventario</a>
    </section>
</div>

<div class="ew-grid ew-grid-2">
    <section class="ew-card">
        <h2>Leads por estado</h2>
        <c:choose>
            <c:when test="${empty resumen.leadsPorEstado}">
                <p class="ew-texto-suave">Sin leads registrados.</p>
            </c:when>
            <c:otherwise>
                <ul class="ew-barras">
                    <c:forEach var="entry" items="${resumen.leadsPorEstado}">
                        <li>
                            <span><c:out value="${entry.key}"/></span>
                            <strong><c:out value="${entry.value}"/></strong>
                        </li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
        <a class="ew-btn ew-btn-outline ew-btn-sm" href="${ctx}/crm">Gestionar CRM</a>
    </section>

    <section class="ew-card">
        <h2>Entregas por estado</h2>
        <c:choose>
            <c:when test="${empty resumen.entregasPorEstado}">
                <p class="ew-texto-suave">Sin entregas registradas.</p>
            </c:when>
            <c:otherwise>
                <ul class="ew-barras">
                    <c:forEach var="entry" items="${resumen.entregasPorEstado}">
                        <li>
                            <span><c:out value="${entry.key}"/></span>
                            <strong><c:out value="${entry.value}"/></strong>
                        </li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
        <a class="ew-btn ew-btn-outline ew-btn-sm" href="${ctx}/pedidos">Ver pedidos</a>
    </section>
</div>

<%@ include file="/WEB-INF/views/comun/privado-footer.jspf" %>
