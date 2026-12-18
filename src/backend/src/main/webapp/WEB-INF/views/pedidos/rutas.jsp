<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tituloPagina" value="Rutas de reparto"/>
<c:set var="seccionActiva" value="pedidos"/>
<%@ include file="/WEB-INF/views/comun/privado-header.jspf" %>

<div class="ew-page-head">
    <div>
        <p class="ew-eyebrow">Logística</p>
        <h1>Rutas de reparto</h1>
        <p class="ew-texto-suave">Agrupa entregas del mismo repartidor y define el orden de visita.</p>
    </div>
    <div class="ew-acciones">
        <a class="ew-btn ew-btn-outline" href="${ctx}/pedidos">← Volver a pedidos</a>
    </div>
</div>

<div class="ew-dos-columnas">
    <section>
        <c:choose>
            <c:when test="${empty rutas}">
                <div class="ew-card ew-vacio">
                    <h2>Aún no hay rutas</h2>
                    <p>Crea la primera ruta programando un repartidor y una fecha.</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="ew-card-lista">
                    <c:forEach var="r" items="${rutas}">
                        <article class="ew-card ew-ruta-card">
                            <div class="ew-ruta-card-head">
                                <div>
                                    <h2><c:out value="${r.nombre}"/></h2>
                                    <p class="ew-texto-suave">Repartidor: <strong><c:out value="${r.nombreRepartidor}"/></strong></p>
                                </div>
                                <span class="ew-badge"><c:out value="${r.fechaTexto}"/></span>
                            </div>
                            <p class="ew-texto-suave"><c:out value="${r.totalEntregas}"/> entrega(s) programada(s).</p>
                            <a class="ew-btn ew-btn-outline ew-btn-sm" href="${ctx}/pedidos/rutas/ver?id=${r.idRuta}">Ver y ordenar ruta →</a>
                        </article>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>

    <aside class="ew-card">
        <h2>Nueva ruta</h2>
        <c:choose>
            <c:when test="${empty repartidores}">
                <div class="ew-alert ew-alert-info">No hay repartidores activos. Crea un usuario con rol Repartidor para programar rutas.</div>
            </c:when>
            <c:otherwise>
                <form method="post" action="${ctx}/pedidos/rutas/crear" class="ew-form">
                    <div class="ew-field">
                        <label for="idRepartidor">Repartidor</label>
                        <select id="idRepartidor" name="idRepartidor" required>
                            <option value="">Selecciona un repartidor</option>
                            <c:forEach var="rep" items="${repartidores}">
                                <option value="${rep.idUsuario}"><c:out value="${rep.nombre}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="ew-field">
                        <label for="nombre">Nombre de la ruta</label>
                        <input id="nombre" name="nombre" type="text" maxlength="100" required placeholder="Ej. Ruta Norte mañana">
                    </div>
                    <div class="ew-field">
                        <label for="fecha">Fecha de la ruta</label>
                        <input id="fecha" name="fecha" type="date" required>
                    </div>
                    <button type="submit" class="ew-btn ew-btn-primary ew-btn-bloque">Crear ruta</button>
                </form>
            </c:otherwise>
        </c:choose>
    </aside>
</div>

<%@ include file="/WEB-INF/views/comun/privado-footer.jspf" %>
