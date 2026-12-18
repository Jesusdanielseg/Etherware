<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tituloPagina" value="${empty usuarioEditar ? 'Nuevo usuario' : 'Editar usuario'}" scope="request"/>
<c:set var="seccionActiva" value="usuarios" scope="request"/>
<%@ include file="/WEB-INF/views/comun/privado-header.jspf" %>

<div class="ew-pagina-cabecera">
    <div>
        <p class="ew-eyebrow">Seguridad y accesos</p>
        <h1>
            <c:choose>
                <c:when test="${empty usuarioEditar}">Registrar usuario</c:when>
                <c:otherwise>Editar usuario</c:otherwise>
            </c:choose>
        </h1>
        <p class="ew-texto-suave">Asigna un rol y mantén el correo electrónico único por persona.</p>
    </div>
    <a class="ew-btn ew-btn-outline" href="${ctx}/usuarios">Volver al listado</a>
</div>

<section class="ew-card ew-card-formulario">
    <form method="post" action="${ctx}/usuarios/guardar" class="ew-form">
        <c:if test="${not empty usuarioEditar}">
            <input type="hidden" name="idUsuario" value="${usuarioEditar.idUsuario}">
        </c:if>
        <div class="ew-grid ew-grid-2">
            <div class="ew-field">
                <label for="nombre">Nombre completo *</label>
                <input id="nombre" name="nombre" type="text" maxlength="120" required
                       value="<c:out value='${usuarioEditar.nombre}'/>">
            </div>
            <div class="ew-field">
                <label for="email">Correo electrónico *</label>
                <input id="email" name="email" type="email" maxlength="120" required
                       value="<c:out value='${usuarioEditar.email}'/>">
            </div>
            <div class="ew-field">
                <label for="idRol">Rol *</label>
                <select id="idRol" name="idRol" required>
                    <c:forEach var="rol" items="${roles}">
                        <option value="${rol.idRol}"
                                <c:if test="${rol.idRol == (empty usuarioEditar ? 4 : usuarioEditar.idRol)}">selected</c:if>>
                            <c:out value="${rol.nombre}"/>
                        </option>
                    </c:forEach>
                </select>
                <small class="ew-ayuda">
                    Admin: todo · Bodega: inventario · Coordinador: pedidos y rutas ·
                    Vendedor: pedidos y CRM · Repartidor: sus entregas.
                </small>
            </div>
            <div class="ew-field">
                <label for="password">
                    Contraseña <c:if test="${empty usuarioEditar}">*</c:if>
                </label>
                <input id="password" name="password" type="password" minlength="8" maxlength="72"
                       autocomplete="new-password"
                       <c:if test="${empty usuarioEditar}">required</c:if>
                       placeholder="${empty usuarioEditar ? 'Mínimo 8 caracteres' : 'Dejar vacío para conservar'}">
                <small class="ew-ayuda">Entre 8 y 72 caracteres, con al menos una letra y un número.</small>
            </div>
        </div>
        <div class="ew-field ew-field-check">
            <label>
                <input type="checkbox" name="activo" value="1"
                       <c:if test="${empty usuarioEditar || usuarioEditar.activo}">checked</c:if>>
                Usuario activo (puede iniciar sesión)
            </label>
        </div>
        <div class="ew-acciones">
            <button class="ew-btn ew-btn-primary" type="submit">
                <c:choose>
                    <c:when test="${empty usuarioEditar}">Registrar usuario</c:when>
                    <c:otherwise>Guardar cambios</c:otherwise>
                </c:choose>
            </button>
            <a class="ew-btn ew-btn-outline" href="${ctx}/usuarios">Cancelar</a>
        </div>
    </form>
</section>

<%@ include file="/WEB-INF/views/comun/privado-footer.jspf" %>
