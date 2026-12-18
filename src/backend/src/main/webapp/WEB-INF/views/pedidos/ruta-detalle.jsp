<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tituloPagina" value="Ruta: ${ruta.nombre}"/>
<c:set var="seccionActiva" value="pedidos"/>
<%@ include file="/WEB-INF/views/comun/privado-header.jspf" %>

<div class="ew-page-head">
    <div>
        <p class="ew-eyebrow">Ruta de reparto</p>
        <h1><c:out value="${ruta.nombre}"/></h1>
        <p class="ew-texto-suave">Repartidor: <strong><c:out value="${ruta.nombreRepartidor}"/></strong> · Fecha: <c:out value="${ruta.fechaTexto}"/></p>
    </div>
    <div class="ew-acciones">
        <a class="ew-btn ew-btn-outline" href="${ctx}/pedidos/rutas">← Todas las rutas</a>
    </div>
</div>

<section class="ew-card">
    <div class="ew-card-head">
        <div>
            <h2>Entregas programadas (<c:out value="${entregasRuta.size()}"/>)</h2>
            <p class="ew-texto-suave">Ajusta el número de orden de visita y guarda. Los órdenes deben ser enteros positivos y no repetirse.</p>
        </div>
    </div>
    <c:choose>
        <c:when test="${empty entregasRuta}">
            <div class="ew-vacio">
                <p>Esta ruta todavía no tiene entregas asignadas. Agrega entregas disponibles de la lista inferior.</p>
            </div>
        </c:when>
        <c:otherwise>
            <form method="post" action="${ctx}/pedidos/rutas/ordenar" class="ew-form">
                <input type="hidden" name="idRuta" value="${ruta.idRuta}">
                <div class="ew-table-wrap">
                    <table class="ew-table">
                        <thead>
                            <tr>
                                <th>Entrega</th>
                                <th>Pedido</th>
                                <th>Cliente</th>
                                <th>Dirección</th>
                                <th>Estado</th>
                                <th>Orden de visita</th>
                                <th>Detalle</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="e" items="${entregasRuta}">
                                <tr>
                                    <td>#<c:out value="${e.idEntrega}"/></td>
                                    <td><a href="${ctx}/pedidos/ver?id=${e.idPedido}">#<c:out value="${e.idPedido}"/></a></td>
                                    <td>
                                        <c:out value="${e.nombreCliente}"/><br>
                                        <small class="ew-texto-suave"><c:out value="${e.telefonoCliente}"/></small>
                                    </td>
                                    <td><c:out value="${e.direccionEntrega}"/></td>
                                    <td><span class="ew-badge ew-badge-${e.estado}"><c:out value="${e.estadoTexto}"/></span></td>
                                    <td>
                                        <label class="ew-sr-only" for="orden_${e.idEntrega}">Orden de la entrega #${e.idEntrega}</label>
                                        <input class="ew-input-orden" id="orden_${e.idEntrega}" name="orden_${e.idEntrega}" type="number" min="1" step="1" required value="${e.ordenVisita}">
                                    </td>
                                    <td><a class="ew-btn ew-btn-outline ew-btn-sm" href="${ctx}/pedidos/ver?id=${e.idPedido}">Ver pedido</a></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
                <div class="ew-acciones">
                    <button type="submit" class="ew-btn ew-btn-primary">Guardar orden de visitas</button>
                </div>
            </form>
        </c:otherwise>
    </c:choose>
</section>

<section class="ew-card">
    <h2>Entregas disponibles para agregar</h2>
    <p class="ew-texto-suave">Solo se muestran entregas sin ruta asignada del repartidor <strong><c:out value="${ruta.nombreRepartidor}"/></strong>. Se agregarán en el orden en que aparecen.</p>
    <c:choose>
        <c:when test="${empty entregasDisponibles}">
            <p class="ew-texto-suave">No hay entregas disponibles sin ruta para este repartidor.</p>
        </c:when>
        <c:otherwise>
            <form method="post" action="${ctx}/pedidos/rutas/agregar" class="ew-form">
                <input type="hidden" name="idRuta" value="${ruta.idRuta}">
                <div class="ew-table-wrap">
                    <table class="ew-table">
                        <thead>
                            <tr>
                                <th>Agregar</th>
                                <th>Entrega</th>
                                <th>Pedido</th>
                                <th>Cliente</th>
                                <th>Dirección</th>
                                <th>Estado</th>
                                <th>Total</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="d" items="${entregasDisponibles}">
                                <tr>
                                    <td>
                                        <label class="ew-sr-only" for="entrega_${d.idEntrega}">Seleccionar entrega #${d.idEntrega}</label>
                                        <input id="entrega_${d.idEntrega}" name="idEntrega" type="checkbox" value="${d.idEntrega}">
                                    </td>
                                    <td>#<c:out value="${d.idEntrega}"/></td>
                                    <td><a href="${ctx}/pedidos/ver?id=${d.idPedido}">#<c:out value="${d.idPedido}"/></a></td>
                                    <td>
                                        <c:out value="${d.nombreCliente}"/><br>
                                        <small class="ew-texto-suave"><c:out value="${d.telefonoCliente}"/></small>
                                    </td>
                                    <td><c:out value="${d.direccionEntrega}"/></td>
                                    <td><span class="ew-badge ew-badge-${d.estado}"><c:out value="${d.estadoTexto}"/></span></td>
                                    <td class="ew-numero"><c:out value="${d.totalPedidoTexto}"/></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
                <div class="ew-acciones">
                    <button type="submit" class="ew-btn ew-btn-primary">Agregar seleccionadas</button>
                </div>
            </form>
        </c:otherwise>
    </c:choose>
</section>

<%@ include file="/WEB-INF/views/comun/privado-footer.jspf" %>
