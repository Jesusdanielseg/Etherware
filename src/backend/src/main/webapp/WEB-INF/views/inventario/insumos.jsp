<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tituloPagina" value="Insumos" scope="request"/>
<c:set var="seccionActiva" value="inventario" scope="request"/>
<%@ include file="/WEB-INF/views/comun/privado-header.jspf" %>

<div class="ew-pagina-cabecera">
    <div>
        <p class="ew-eyebrow">Módulo de inventario</p>
        <h1>Insumos y materias primas</h1>
        <p class="ew-texto-suave">
            Los insumos se controlan por separado de los productos terminados.
        </p>
    </div>
    <a class="ew-btn ew-btn-outline" href="${ctx}/inventario/insumos">Nuevo insumo</a>
</div>

<nav class="ew-subnav" aria-label="Secciones de inventario">
    <a class="ew-subnav-link" href="${ctx}/inventario/productos">Productos</a>
    <a class="ew-subnav-link activo" href="${ctx}/inventario/insumos">Insumos</a>
    <a class="ew-subnav-link" href="${ctx}/inventario/movimientos">Movimientos</a>
    <a class="ew-subnav-link" href="${ctx}/inventario/reporte">Reporte</a>
</nav>

<form class="ew-card ew-filtros" method="get" action="${ctx}/inventario/insumos">
    <div class="ew-field">
        <label for="q">Buscar</label>
        <input id="q" type="search" name="q" maxlength="100"
               value="<c:out value='${q}'/>" placeholder="Nombre o categoría">
    </div>
    <div class="ew-field">
        <label for="categoria">Categoría</label>
        <select id="categoria" name="categoria">
            <option value="">Todas</option>
            <c:forEach var="cat" items="${categorias}">
                <option value="<c:out value='${cat}'/>"
                        <c:if test="${categoriaSeleccionada == cat}">selected</c:if>>
                    <c:out value="${cat}"/>
                </option>
            </c:forEach>
        </select>
    </div>
    <div class="ew-field ew-field-check">
        <label>
            <input type="checkbox" name="alerta" value="1"
                   <c:if test="${soloAlerta}">checked</c:if>>
            Solo stock bajo
        </label>
    </div>
    <div class="ew-field ew-field-check">
        <label>
            <input type="checkbox" name="activos" value="1"
                   <c:if test="${soloActivos}">checked</c:if>>
            Solo activos
        </label>
    </div>
    <div class="ew-acciones">
        <button class="ew-btn ew-btn-primary" type="submit">Filtrar</button>
        <a class="ew-btn ew-btn-outline" href="${ctx}/inventario/insumos">Limpiar</a>
    </div>
</form>

<div class="ew-inventario-layout">
    <section class="ew-card">
        <h2>Listado de insumos</h2>
        <c:choose>
            <c:when test="${empty insumos}">
                <p class="ew-texto-suave">No se encontraron insumos con los filtros aplicados.</p>
            </c:when>
            <c:otherwise>
                <div class="ew-table-wrap">
                    <table class="ew-table">
                        <thead>
                        <tr>
                            <th>Insumo</th>
                            <th>Costo unitario</th>
                            <th>Stock</th>
                            <th>Valor inventario</th>
                            <th>Estado</th>
                            <th>Acciones</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="i" items="${insumos}">
                            <tr>
                                <td>
                                    <strong><c:out value="${i.nombre}"/></strong>
                                    <small class="ew-bloque">
                                        <c:out value="${i.categoria}"/> · <c:out value="${i.unidad}"/>
                                    </small>
                                </td>
                                <td><c:out value="${i.costoUnitarioTexto}"/></td>
                                <td>
                                    <strong><c:out value="${i.stockActual}"/></strong>
                                    <c:if test="${i.stockBajo}">
                                        <span class="ew-badge ew-badge-peligro">Bajo</span>
                                    </c:if>
                                    <small class="ew-bloque">Mín. <c:out value="${i.stockMinimo}"/></small>
                                </td>
                                <td><c:out value="${i.valorInventarioTexto}"/></td>
                                <td>
                                    <span class="ew-badge ${i.activo ? 'ew-badge-ok' : 'ew-badge-neutro'}">
                                        <c:out value="${i.activo ? 'Activo' : 'Inactivo'}"/>
                                    </span>
                                </td>
                                <td>
                                    <div class="ew-acciones-fila">
                                        <a class="ew-btn ew-btn-outline ew-btn-sm"
                                           href="${ctx}/inventario/insumos?editar=${i.idInsumo}">
                                            Editar
                                        </a>
                                        <form method="post" action="${ctx}/inventario/insumos"
                                              data-confirm="¿Eliminar el insumo ${i.nombre}?">
                                            <input type="hidden" name="accion" value="eliminar">
                                            <input type="hidden" name="idInsumo" value="${i.idInsumo}">
                                            <button class="ew-btn ew-btn-peligro ew-btn-sm" type="submit">
                                                Eliminar
                                            </button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>

    <aside class="ew-card">
        <h2>
            <c:choose>
                <c:when test="${empty insumoEditar}">Registrar insumo</c:when>
                <c:otherwise>Editar insumo</c:otherwise>
            </c:choose>
        </h2>
        <form method="post" action="${ctx}/inventario/insumos" class="ew-form">
            <input type="hidden" name="accion" value="guardar">
            <c:if test="${not empty insumoEditar}">
                <input type="hidden" name="idInsumo" value="${insumoEditar.idInsumo}">
                <p class="ew-nota">
                    Stock actual: <strong><c:out value="${insumoEditar.stockActual}"/></strong>
                    <c:out value="${insumoEditar.unidad}"/>. Para modificarlo registra un movimiento.
                </p>
            </c:if>
            <div class="ew-field">
                <label for="nombre">Nombre *</label>
                <input id="nombre" name="nombre" type="text" maxlength="100" required
                       value="<c:out value='${insumoEditar.nombre}'/>">
            </div>
            <div class="ew-field">
                <label for="categoria">Categoría *</label>
                <input id="categoria" name="categoria" type="text" maxlength="60" required
                       list="categoriasInsumo" value="<c:out value='${insumoEditar.categoria}'/>">
                <datalist id="categoriasInsumo">
                    <c:forEach var="cat" items="${categorias}">
                        <option value="<c:out value='${cat}'/>"></option>
                    </c:forEach>
                </datalist>
            </div>
            <div class="ew-field">
                <label for="unidad">Unidad de medida *</label>
                <input id="unidad" name="unidad" type="text" maxlength="30" required
                       placeholder="Ej. Gramo, Litro, Unidad"
                       value="<c:out value='${insumoEditar.unidad}'/>">
            </div>
            <div class="ew-grid ew-grid-2">
                <div class="ew-field">
                    <label for="costo">Costo unitario *</label>
                    <input id="costo" name="costo" type="number" min="0" step="0.01" required
                           value="${empty insumoEditar ? '' : insumoEditar.costoUnitario}">
                </div>
                <div class="ew-field">
                    <label for="stockMinimo">Stock mínimo *</label>
                    <input id="stockMinimo" name="stockMinimo" type="number" min="0" step="1" required
                           value="${empty insumoEditar ? 0 : insumoEditar.stockMinimo}">
                </div>
            </div>
            <div class="ew-field ew-field-check">
                <label>
                    <input type="checkbox" name="activo" value="1"
                           <c:if test="${empty insumoEditar || insumoEditar.activo}">checked</c:if>>
                    Insumo activo
                </label>
            </div>
            <c:if test="${empty insumoEditar}">
                <p class="ew-ayuda">El insumo se crea con stock 0. Luego registra una ENTRADA.</p>
            </c:if>
            <div class="ew-acciones">
                <button class="ew-btn ew-btn-primary" type="submit">
                    <c:choose>
                        <c:when test="${empty insumoEditar}">Registrar</c:when>
                        <c:otherwise>Guardar cambios</c:otherwise>
                    </c:choose>
                </button>
                <c:if test="${not empty insumoEditar}">
                    <a class="ew-btn ew-btn-outline" href="${ctx}/inventario/insumos">Cancelar</a>
                </c:if>
            </div>
        </form>
    </aside>
</div>

<%@ include file="/WEB-INF/views/comun/privado-footer.jspf" %>
