<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tituloPagina" value="Catálogo" scope="request"/>
<c:set var="seccionActiva" value="catalogo" scope="request"/>
<%@ include file="/WEB-INF/views/comun/publico-header.jspf" %>

<section class="ew-hero">
    <div class="ew-hero-texto">
        <p class="ew-eyebrow">Fresas con crema · Arequipe · Chocolate</p>
        <h1>Fresitas, hechas para consentirte</h1>
        <p>Elige tus postres favoritos, arma tu pedido y confírmalo por WhatsApp.
           Validamos cada pago de forma manual antes de preparar tu entrega.</p>
    </div>
    <img class="ew-hero-img" src="${ctx}/assets/img/fresas-crema-arequipe.png"
         alt="Postre de fresas con crema y arequipe">
</section>

<section class="ew-seccion" aria-labelledby="titulo-catalogo">
    <div class="ew-seccion-cabecera">
        <div>
            <h2 id="titulo-catalogo">Nuestro catálogo</h2>
            <p class="ew-texto-suave">Productos disponibles para pedido inmediato.</p>
        </div>
        <form class="ew-filtros-inline" method="get" action="${ctx}/catalogo" role="search">
            <div class="ew-field ew-field-inline">
                <label class="ew-sr-only" for="q">Buscar producto</label>
                <input id="q" type="search" name="q" maxlength="100"
                       value="<c:out value='${q}'/>" placeholder="Buscar por nombre o categoría">
            </div>
            <div class="ew-field ew-field-inline">
                <label class="ew-sr-only" for="categoria">Categoría</label>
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
            <button class="ew-btn ew-btn-primary" type="submit">Buscar</button>
            <c:if test="${not empty q || not empty categoriaSeleccionada}">
                <a class="ew-btn ew-btn-outline" href="${ctx}/catalogo">Limpiar</a>
            </c:if>
        </form>
    </div>

    <c:choose>
        <c:when test="${empty productos}">
            <div class="ew-vacio">
                <h3>No encontramos productos</h3>
                <p>Prueba con otra búsqueda o consulta todas las categorías.</p>
                <a class="ew-btn ew-btn-outline" href="${ctx}/catalogo">Ver todo el catálogo</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="ew-product-grid">
                <c:forEach var="p" items="${productos}">
                    <article class="ew-product-card">
                        <div class="ew-product-img">
                            <c:choose>
                                <c:when test="${not empty p.imagenUrl}">
                                    <img src="<c:url value='${p.imagenUrl}'/>"
                                         alt="<c:out value='${p.nombre}'/>" loading="lazy">
                                </c:when>
                                <c:otherwise>
                                    <img src="${ctx}/assets/img/etherware-marca-fresa.svg"
                                         alt="<c:out value='${p.nombre}'/>" loading="lazy">
                                </c:otherwise>
                            </c:choose>
                            <span class="ew-badge ew-badge-suave"><c:out value="${p.categoria}"/></span>
                        </div>
                        <div class="ew-product-body">
                            <h3><c:out value="${p.nombre}"/></h3>
                            <p class="ew-product-precio"><c:out value="${p.precioTexto}"/></p>
                            <p class="ew-texto-suave">
                                Presentación: <c:out value="${p.unidad}"/>
                                · Disponibles: <strong><c:out value="${p.stockActual}"/></strong>
                            </p>
                            <c:choose>
                                <c:when test="${p.stockActual > 0}">
                                    <form method="post" action="${ctx}/carrito" class="ew-form-carrito">
                                        <input type="hidden" name="accion" value="agregar">
                                        <input type="hidden" name="idProducto" value="${p.idProducto}">
                                        <label class="ew-sr-only" for="cant_${p.idProducto}">Cantidad</label>
                                        <input id="cant_${p.idProducto}" type="number" name="cantidad"
                                               value="1" min="1" max="${p.stockActual}" step="1" required>
                                        <button class="ew-btn ew-btn-primary" type="submit">Agregar</button>
                                    </form>
                                </c:when>
                                <c:otherwise>
                                    <button class="ew-btn ew-btn-outline ew-btn-bloque" type="button" disabled>
                                        Agotado
                                    </button>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </article>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</section>

<%@ include file="/WEB-INF/views/comun/publico-footer.jspf" %>
