<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tituloPagina" value="Productos" scope="request"/>
<c:set var="seccionActiva" value="inventario" scope="request"/>
<%@ include file="/WEB-INF/views/comun/privado-header.jspf" %>

<div class="ew-pagina-cabecera">
    <div>
        <p class="ew-eyebrow">Módulo de inventario</p>
        <h1>Productos terminados</h1>
        <p class="ew-texto-suave">
            El stock se modifica únicamente mediante movimientos de inventario.
        </p>
    </div>
    <a class="ew-btn ew-btn-outline" href="${ctx}/inventario/productos">Nuevo producto</a>
</div>

<nav class="ew-subnav" aria-label="Secciones de inventario">
    <a class="ew-subnav-link activo" href="${ctx}/inventario/productos">Productos</a>
    <a class="ew-subnav-link" href="${ctx}/inventario/insumos">Insumos</a>
    <a class="ew-subnav-link" href="${ctx}/inventario/movimientos">Movimientos</a>
    <a class="ew-subnav-link" href="${ctx}/inventario/reporte">Reporte</a>
</nav>

<form class="ew-card ew-filtros" method="get" action="${ctx}/inventario/productos">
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
        <a class="ew-btn ew-btn-outline" href="${ctx}/inventario/productos">Limpiar</a>
    </div>
</form>

<div class="ew-inventario-layout">
    <section class="ew-card">
        <h2>Listado de productos</h2>
        <c:choose>
            <c:when test="${empty productos}">
                <p class="ew-texto-suave">No se encontraron productos con los filtros aplicados.</p>
            </c:when>
            <c:otherwise>
                <div class="ew-table-wrap">
                    <table class="ew-table">
                        <thead>
                        <tr>
                            <th>Producto</th>
                            <th>Precio</th>
                            <th>Stock</th>
                            <th>Estado</th>
                            <th>Acciones</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="p" items="${productos}">
                            <tr>
                                <td>
                                    <strong><c:out value="${p.nombre}"/></strong>
                                    <small class="ew-bloque">
                                        <c:out value="${p.categoria}"/> · <c:out value="${p.unidad}"/>
                                    </small>
                                </td>
                                <td><c:out value="${p.precioTexto}"/></td>
                                <td>
                                    <strong><c:out value="${p.stockActual}"/></strong>
                                    <c:if test="${p.stockBajo}">
                                        <span class="ew-badge ew-badge-peligro">Bajo</span>
                                    </c:if>
                                    <small class="ew-bloque">Mín. <c:out value="${p.stockMinimo}"/></small>
                                </td>
                                <td>
                                    <span class="ew-badge ${p.activo ? 'ew-badge-ok' : 'ew-badge-neutro'}">
                                        <c:out value="${p.activo ? 'Activo' : 'Inactivo'}"/>
                                    </span>
                                </td>
                                <td>
                                    <div class="ew-acciones-fila">
                                        <a class="ew-btn ew-btn-outline ew-btn-sm"
                                           href="${ctx}/inventario/productos?editar=${p.idProducto}">
                                            Editar
                                        </a>
                                        <form method="post" action="${ctx}/inventario/productos"
                                              data-confirm="¿Eliminar el producto ${p.nombre}?">
                                            <input type="hidden" name="accion" value="eliminar">
                                            <input type="hidden" name="idProducto" value="${p.idProducto}">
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
                <c:when test="${empty productoEditar}">Registrar producto</c:when>
                <c:otherwise>Editar producto</c:otherwise>
            </c:choose>
        </h2>
        <form method="post" action="${ctx}/inventario/productos" class="ew-form">
            <input type="hidden" name="accion" value="guardar">
            <c:if test="${not empty productoEditar}">
                <input type="hidden" name="idProducto" value="${productoEditar.idProducto}">
                <p class="ew-nota">
                    Stock actual: <strong><c:out value="${productoEditar.stockActual}"/></strong>
                    <c:out value="${productoEditar.unidad}"/>. Para modificarlo registra un movimiento.
                </p>
            </c:if>
            <div class="ew-field">
                <label for="nombre">Nombre *</label>
                <input id="nombre" name="nombre" type="text" maxlength="100" required
                       value="<c:out value='${productoEditar.nombre}'/>">
            </div>
            <div class="ew-field">
                <label for="categoria">Categoría *</label>
                <input id="categoria" name="categoria" type="text" maxlength="60" required
                       list="categoriasProducto" value="<c:out value='${productoEditar.categoria}'/>">
                <datalist id="categoriasProducto">
                    <c:forEach var="cat" items="${categorias}">
                        <option value="<c:out value='${cat}'/>"></option>
                    </c:forEach>
                </datalist>
            </div>
            <div class="ew-field">
                <label for="unidad">Unidad o presentación *</label>
                <input id="unidad" name="unidad" type="text" maxlength="30" required
                       placeholder="Ej. Vaso 12 oz" value="<c:out value='${productoEditar.unidad}'/>">
            </div>
            <div class="ew-grid ew-grid-2">
                <div class="ew-field">
                    <label for="precio">Precio *</label>
                    <input id="precio" name="precio" type="number" min="0" step="0.01" required
                           value="${empty productoEditar ? '' : productoEditar.precio}">
                </div>
                <div class="ew-field">
                    <label for="stockMinimo">Stock mínimo *</label>
                    <input id="stockMinimo" name="stockMinimo" type="number" min="0" step="1" required
                           value="${empty productoEditar ? 0 : productoEditar.stockMinimo}">
                </div>
            </div>
            <div class="ew-field">
                <label for="imagenUrl">Imagen (opcional)</label>
                <input id="imagenUrl" name="imagenUrl" type="text" maxlength="255"
                       placeholder="/assets/img/producto.png o https://..."
                       value="<c:out value='${productoEditar.imagenUrl}'/>">
                <small class="ew-ayuda">Ruta local /assets/img/... o URL http(s).</small>
            </div>
            <div class="ew-field ew-field-check">
                <label>
                    <input type="checkbox" name="activo" value="1"
                           <c:if test="${empty productoEditar || productoEditar.activo}">checked</c:if>>
                    Producto activo para venta
                </label>
            </div>
            <c:if test="${empty productoEditar}">
                <p class="ew-ayuda">El producto se crea con stock 0. Luego registra una ENTRADA.</p>
            </c:if>
            <div class="ew-acciones">
                <button class="ew-btn ew-btn-primary" type="submit">
                    <c:choose>
                        <c:when test="${empty productoEditar}">Registrar</c:when>
                        <c:otherwise>Guardar cambios</c:otherwise>
                    </c:choose>
                </button>
                <c:if test="${not empty productoEditar}">
                    <a class="ew-btn ew-btn-outline" href="${ctx}/inventario/productos">Cancelar</a>
                </c:if>
            </div>
        </form>
    </aside>
</div>

<%@ include file="/WEB-INF/views/comun/privado-footer.jspf" %>
