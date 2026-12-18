<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tituloPagina" value="Movimientos" scope="request"/>
<c:set var="seccionActiva" value="inventario" scope="request"/>
<%@ include file="/WEB-INF/views/comun/privado-header.jspf" %>

<div class="ew-pagina-cabecera">
    <div>
        <p class="ew-eyebrow">Módulo de inventario</p>
        <h1>Movimientos de inventario</h1>
        <p class="ew-texto-suave">
            Cada entrada, salida o devolución actualiza el stock del producto o insumo seleccionado.
        </p>
    </div>
</div>

<nav class="ew-subnav" aria-label="Secciones de inventario">
    <a class="ew-subnav-link" href="${ctx}/inventario/productos">Productos</a>
    <a class="ew-subnav-link" href="${ctx}/inventario/insumos">Insumos</a>
    <a class="ew-subnav-link activo" href="${ctx}/inventario/movimientos">Movimientos</a>
    <a class="ew-subnav-link" href="${ctx}/inventario/reporte">Reporte</a>
</nav>

<form class="ew-card ew-filtros" method="get" action="${ctx}/inventario/movimientos">
    <div class="ew-field">
        <label for="q">Buscar</label>
        <input id="q" type="search" name="q" maxlength="100"
               value="<c:out value='${q}'/>" placeholder="Ítem, usuario o nota">
    </div>
    <div class="ew-field">
        <label for="tipo">Tipo</label>
        <select id="tipo" name="tipo">
            <option value="">Todos</option>
            <option value="ENTRADA" <c:if test="${tipoSeleccionado == 'ENTRADA'}">selected</c:if>>Entrada</option>
            <option value="SALIDA" <c:if test="${tipoSeleccionado == 'SALIDA'}">selected</c:if>>Salida</option>
            <option value="DEVOLUCION" <c:if test="${tipoSeleccionado == 'DEVOLUCION'}">selected</c:if>>Devolución</option>
        </select>
    </div>
    <div class="ew-acciones">
        <button class="ew-btn ew-btn-primary" type="submit">Filtrar</button>
        <a class="ew-btn ew-btn-outline" href="${ctx}/inventario/movimientos">Limpiar</a>
    </div>
</form>

<div class="ew-inventario-layout">
    <section class="ew-card">
        <h2>Historial de movimientos</h2>
        <c:choose>
            <c:when test="${empty movimientos}">
                <p class="ew-texto-suave">No hay movimientos registrados para los filtros seleccionados.</p>
            </c:when>
            <c:otherwise>
                <div class="ew-table-wrap">
                    <table class="ew-table">
                        <thead>
                        <tr>
                            <th>Fecha</th>
                            <th>Ítem</th>
                            <th>Tipo</th>
                            <th>Cantidad</th>
                            <th>Usuario</th>
                            <th>Nota</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="m" items="${movimientos}">
                            <tr>
                                <td class="ew-texto-nowrap"><c:out value="${m.fechaTexto}"/></td>
                                <td><strong><c:out value="${m.descripcionItem}"/></strong></td>
                                <td>
                                    <span class="ew-badge ${m.tipoMovimiento == 'ENTRADA' ? 'ew-badge-ok' : (m.tipoMovimiento == 'SALIDA' ? 'ew-badge-aviso' : 'ew-badge-neutro')}">
                                        <c:out value="${m.tipoMovimiento}"/>
                                    </span>
                                </td>
                                <td><strong><c:out value="${m.cantidad}"/></strong></td>
                                <td><c:out value="${m.nombreUsuario}"/></td>
                                <td><c:out value="${empty m.nota ? '—' : m.nota}"/></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>

    <aside class="ew-card">
        <h2>Registrar movimiento</h2>
        <form method="post" action="${ctx}/inventario/movimientos" class="ew-form" id="formMovimiento">
            <p class="ew-nota">
                Selecciona un producto <strong>o</strong> un insumo, nunca ambos a la vez.
            </p>
            <div class="ew-field">
                <label for="idProducto">Producto</label>
                <select id="idProducto" name="idProducto" data-movimiento-item>
                    <option value="">Sin producto</option>
                    <c:forEach var="p" items="${productos}">
                        <option value="${p.idProducto}">
                            <c:out value="${p.nombre}"/> (<c:out value="${p.unidad}"/>)
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="ew-field">
                <label for="idInsumo">Insumo</label>
                <select id="idInsumo" name="idInsumo" data-movimiento-item>
                    <option value="">Sin insumo</option>
                    <c:forEach var="i" items="${insumos}">
                        <option value="${i.idInsumo}">
                            <c:out value="${i.nombre}"/> (<c:out value="${i.unidad}"/>)
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="ew-grid ew-grid-2">
                <div class="ew-field">
                    <label for="tipoMovimiento">Tipo *</label>
                    <select id="tipoMovimiento" name="tipoMovimiento" required>
                        <option value="ENTRADA">Entrada</option>
                        <option value="SALIDA">Salida</option>
                        <option value="DEVOLUCION">Devolución</option>
                    </select>
                </div>
                <div class="ew-field">
                    <label for="cantidad">Cantidad *</label>
                    <input id="cantidad" name="cantidad" type="number" min="1" step="1" required>
                </div>
            </div>
            <div class="ew-field">
                <label for="nota">Nota (opcional)</label>
                <input id="nota" name="nota" type="text" maxlength="255"
                       placeholder="Motivo o referencia del movimiento">
            </div>
            <p class="ew-ayuda">Una salida no puede dejar el stock en negativo.</p>
            <button class="ew-btn ew-btn-primary ew-btn-bloque" type="submit">Registrar movimiento</button>
        </form>
    </aside>
</div>

<%@ include file="/WEB-INF/views/comun/privado-footer.jspf" %>
