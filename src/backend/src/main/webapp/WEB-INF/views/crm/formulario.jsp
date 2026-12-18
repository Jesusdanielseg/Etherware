<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tituloPagina" value="${empty leadEditar ? 'Nuevo lead' : 'Editar lead'}" scope="request"/>
<c:set var="seccionActiva" value="crm" scope="request"/>
<%@ include file="/WEB-INF/views/comun/privado-header.jspf" %>

<div class="ew-pagina-cabecera">
    <div>
        <p class="ew-eyebrow">Relación con clientes</p>
        <h1>
            <c:choose>
                <c:when test="${empty leadEditar}">Registrar lead</c:when>
                <c:otherwise>Editar lead</c:otherwise>
            </c:choose>
        </h1>
        <p class="ew-texto-suave">El teléfono identifica de forma única a cada prospecto.</p>
    </div>
    <a class="ew-btn ew-btn-outline" href="${ctx}/crm">Volver al CRM</a>
</div>

<section class="ew-card ew-card-formulario">
    <form method="post" action="${ctx}/crm/guardar" class="ew-form">
        <c:if test="${not empty leadEditar}">
            <input type="hidden" name="idLead" value="${leadEditar.idLead}">
        </c:if>
        <div class="ew-grid ew-grid-2">
            <div class="ew-field">
                <label for="nombre">Nombre completo *</label>
                <input id="nombre" name="nombre" type="text" maxlength="100" required
                       value="<c:out value='${leadEditar.nombre}'/>">
            </div>
            <div class="ew-field">
                <label for="telefono">Teléfono / WhatsApp *</label>
                <input id="telefono" name="telefono" type="tel" maxlength="20" required
                       placeholder="Ej. 3001234567" value="<c:out value='${leadEditar.telefono}'/>">
                <small class="ew-ayuda">Entre 7 y 15 dígitos numéricos.</small>
            </div>
            <div class="ew-field">
                <label for="origen">Origen *</label>
                <input id="origen" name="origen" type="text" maxlength="30" required
                       placeholder="Ej. Instagram, Voz a voz, Evento"
                       value="<c:out value='${leadEditar.origen}'/>">
            </div>
            <div class="ew-field">
                <label for="zona">Zona</label>
                <select id="zona" name="zona">
                    <option value="">Sin definir</option>
                    <option value="NORTE" <c:if test="${leadEditar.zona == 'NORTE'}">selected</c:if>>Norte</option>
                    <option value="CENTRO" <c:if test="${leadEditar.zona == 'CENTRO'}">selected</c:if>>Centro</option>
                    <option value="SUR" <c:if test="${leadEditar.zona == 'SUR'}">selected</c:if>>Sur</option>
                </select>
            </div>
            <div class="ew-field">
                <label for="temperatura">Temperatura</label>
                <select id="temperatura" name="temperatura">
                    <option value="">Sin definir</option>
                    <option value="FRIO" <c:if test="${leadEditar.temperatura == 'FRIO'}">selected</c:if>>Frío</option>
                    <option value="TIBIO" <c:if test="${leadEditar.temperatura == 'TIBIO'}">selected</c:if>>Tibio</option>
                    <option value="CALIENTE" <c:if test="${leadEditar.temperatura == 'CALIENTE'}">selected</c:if>>Caliente</option>
                </select>
            </div>
            <div class="ew-field">
                <label for="estado">Estado *</label>
                <select id="estado" name="estado" required>
                    <option value="NUEVO" <c:if test="${empty leadEditar || leadEditar.estado == 'NUEVO'}">selected</c:if>>Nuevo</option>
                    <option value="CONTACTADO" <c:if test="${leadEditar.estado == 'CONTACTADO'}">selected</c:if>>Contactado</option>
                    <option value="CONVERTIDO" <c:if test="${leadEditar.estado == 'CONVERTIDO'}">selected</c:if>>Convertido</option>
                    <option value="DESCARTADO" <c:if test="${leadEditar.estado == 'DESCARTADO'}">selected</c:if>>Descartado</option>
                </select>
            </div>
        </div>
        <c:if test="${not empty leadEditar && not empty leadEditar.ultimoContactoTexto}">
            <p class="ew-nota">Último contacto registrado: <c:out value="${leadEditar.ultimoContactoTexto}"/></p>
        </c:if>
        <div class="ew-acciones">
            <button class="ew-btn ew-btn-primary" type="submit">
                <c:choose>
                    <c:when test="${empty leadEditar}">Registrar lead</c:when>
                    <c:otherwise>Guardar cambios</c:otherwise>
                </c:choose>
            </button>
            <a class="ew-btn ew-btn-outline" href="${ctx}/crm">Cancelar</a>
        </div>
    </form>
</section>

<%@ include file="/WEB-INF/views/comun/privado-footer.jspf" %>
