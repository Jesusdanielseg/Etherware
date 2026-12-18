<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tituloPagina" value="Reporte de inventario" scope="request"/>
<c:set var="seccionActiva" value="inventario" scope="request"/>
<%@ include file="/WEB-INF/views/comun/privado-header.jspf" %>

<div class="ew-pagina-cabecera">
    <div>
        <p class="ew-eyebrow">Módulo de inventario</p>
        <h1>Reporte de inventario</h1>
        <p class="ew-texto-suave">
            Consulta el stock valorizado y descarga el reporte en PDF o Excel.
        </p>
    </div>
</div>

<nav class="ew-subnav" aria-label="Secciones de inventario">
    <a class="ew-subnav-link" href="${ctx}/inventario/productos">Productos</a>
    <a class="ew-subnav-link" href="${ctx}/inventario/insumos">Insumos</a>
    <a class="ew-subnav-link" href="${ctx}/inventario/movimientos">Movimientos</a>
    <a class="ew-subnav-link activo" href="${ctx}/inventario/reporte">Reporte</a>
</nav>

<form class="ew-card ew-filtros" method="get" action="${ctx}/inventario/reporte">
    <div class="ew-field">
        <label for="categoria">Categoría</label>
        <select id="categoria" name="categoria">
            <option value="">Todas las categorías</option>
            <c:forEach var="cat" items="${categorias}">
                <option value="<c:out value='${cat}'/>"
                        <c:if test="${categoriaSeleccionada == cat}">selected</c:if>>
                    <c:out value="${cat}"/>
                </option>
            </c:forEach>
        </select>
    </div>
    <div class="ew-field">
        <label for="desde">Desde</label>
        <input id="desde" type="date" name="desde" value="<c:out value='${desde}'/>">
    </div>
    <div class="ew-field">
        <label for="hasta">Hasta</label>
        <input id="hasta" type="date" name="hasta" value="<c:out value='${hasta}'/>">
    </div>
    <div class="ew-acciones">
        <button class="ew-btn ew-btn-primary" type="submit" name="formato" value="">Ver reporte</button>
        <button class="ew-btn ew-btn-outline" type="submit" name="formato" value="pdf"
                formtarget="_blank">Descargar PDF</button>
        <button class="ew-btn ew-btn-outline" type="submit" name="formato" value="xlsx">
            Descargar Excel
        </button>
    </div>
</form>

<div class="ew-kpi-grid ew-kpi-grid-4">
    <article class="ew-kpi-card">
        <span class="ew-kpi-etiqueta">Generado</span>
        <strong class="ew-kpi-valor ew-kpi-texto"><c:out value="${reporte.fechaGeneracionTexto}"/></strong>
    </article>
    <article class="ew-kpi-card">
        <span class="ew-kpi-etiqueta">Categoría</span>
        <strong class="ew-kpi-valor ew-kpi-texto">
            <c:out value="${empty reporte.categoria ? 'Todas' : reporte.categoria}"/>
        </strong>
    </article>
    <article class="ew-kpi-card">
        <span class="ew-kpi-etiqueta">Valor total estimado</span>
        <strong class="ew-kpi-valor"><c:out value="${reporte.valorTotalTexto}"/></strong>
    </article>
    <article class="ew-kpi-card ew-kpi-alerta">
        <span class="ew-kpi-etiqueta">Alertas de stock</span>
        <strong class="ew-kpi-valor"><c:out value="${reporte.totalAlertas}"/></strong>
    </article>
</div>

<section class="ew-card">
    <div class="ew-seccion-cabecera">
        <div>
            <h2>Detalle valorizado</h2>
            <p class="ew-texto-suave">
                Incluye productos e insumos activos o con movimientos en el rango de fechas.
            </p>
        </div>
    </div>
    <c:choose>
        <c:when test="${empty reporte.filas}">
            <p class="ew-texto-suave">No hay registros para los filtros seleccionados.</p>
        </c:when>
        <c:otherwise>
            <div class="ew-table-wrap">
                <table class="ew-table">
                    <thead>
                    <tr>
                        <th>Tipo</th>
                        <th>Nombre</th>
                        <th>Categoría</th>
                        <th>Unidad</th>
                        <th>Stock actual</th>
                        <th>Stock mínimo</th>
                        <th>Valor unitario</th>
                        <th>Valor total</th>
                        <th>Alerta</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="f" items="${reporte.filas}">
                        <tr>
                            <td><span class="ew-badge ew-badge-suave"><c:out value="${f.tipo}"/></span></td>
                            <td><strong><c:out value="${f.nombre}"/></strong></td>
                            <td><c:out value="${f.categoria}"/></td>
                            <td><c:out value="${f.unidad}"/></td>
                            <td><strong><c:out value="${f.stockActual}"/></strong></td>
                            <td><c:out value="${f.stockMinimo}"/></td>
                            <td><c:out value="${f.valorUnitarioTexto}"/></td>
                            <td><c:out value="${f.valorTotalTexto}"/></td>
                            <td>
                                <c:choose>
                                    <c:when test="${f.alerta}">
                                        <span class="ew-badge ew-badge-peligro">Stock bajo</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="ew-badge ew-badge-ok">OK</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                    <tfoot>
                    <tr>
                        <td colspan="7"><strong>Valor total estimado</strong></td>
                        <td colspan="2"><strong><c:out value="${reporte.valorTotalTexto}"/></strong></td>
                    </tr>
                    </tfoot>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</section>

<%@ include file="/WEB-INF/views/comun/privado-footer.jspf" %>
