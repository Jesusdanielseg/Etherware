<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tituloPagina" value="CRM / Leads" scope="request"/>
<c:set var="seccionActiva" value="crm" scope="request"/>
<%@ include file="/WEB-INF/views/comun/privado-header.jspf" %>

<div class="ew-pagina-cabecera">
    <div>
        <p class="ew-eyebrow">Relación con clientes</p>
        <h1>CRM y seguimiento de leads</h1>
        <p class="ew-texto-suave">
            Registra prospectos, segmenta por zona y temperatura e inicia conversaciones por WhatsApp.
        </p>
    </div>
    <a class="ew-btn ew-btn-primary" href="${ctx}/crm/nuevo">Nuevo lead</a>
</div>

<form class="ew-card ew-filtros ew-filtros-5" method="get" action="${ctx}/crm">
    <div class="ew-field">
        <label for="q">Buscar</label>
        <input id="q" type="search" name="q" maxlength="100"
               value="<c:out value='${q}'/>" placeholder="Nombre, teléfono u origen">
    </div>
    <div class="ew-field">
        <label for="zona">Zona</label>
        <select id="zona" name="zona">
            <option value="">Todas</option>
            <option value="NORTE" <c:if test="${zonaSeleccionada == 'NORTE'}">selected</c:if>>Norte</option>
            <option value="CENTRO" <c:if test="${zonaSeleccionada == 'CENTRO'}">selected</c:if>>Centro</option>
            <option value="SUR" <c:if test="${zonaSeleccionada == 'SUR'}">selected</c:if>>Sur</option>
        </select>
    </div>
    <div class="ew-field">
        <label for="temperatura">Temperatura</label>
        <select id="temperatura" name="temperatura">
            <option value="">Todas</option>
            <option value="FRIO" <c:if test="${temperaturaSeleccionada == 'FRIO'}">selected</c:if>>Frío</option>
            <option value="TIBIO" <c:if test="${temperaturaSeleccionada == 'TIBIO'}">selected</c:if>>Tibio</option>
            <option value="CALIENTE" <c:if test="${temperaturaSeleccionada == 'CALIENTE'}">selected</c:if>>Caliente</option>
        </select>
    </div>
    <div class="ew-field">
        <label for="estado">Estado</label>
        <select id="estado" name="estado">
            <option value="">Todos</option>
            <option value="NUEVO" <c:if test="${estadoSeleccionado == 'NUEVO'}">selected</c:if>>Nuevo</option>
            <option value="CONTACTADO" <c:if test="${estadoSeleccionado == 'CONTACTADO'}">selected</c:if>>Contactado</option>
            <option value="CONVERTIDO" <c:if test="${estadoSeleccionado == 'CONVERTIDO'}">selected</c:if>>Convertido</option>
            <option value="DESCARTADO" <c:if test="${estadoSeleccionado == 'DESCARTADO'}">selected</c:if>>Descartado</option>
        </select>
    </div>
    <div class="ew-acciones">
        <button class="ew-btn ew-btn-primary" type="submit">Filtrar</button>
        <a class="ew-btn ew-btn-outline" href="${ctx}/crm">Limpiar</a>
    </div>
</form>

<c:choose>
    <c:when test="${empty leads}">
        <div class="ew-vacio">
            <h3>No hay leads para mostrar</h3>
            <p>Ajusta los filtros o registra tu primer prospecto.</p>
            <a class="ew-btn ew-btn-primary" href="${ctx}/crm/nuevo">Nuevo lead</a>
        </div>
    </c:when>
    <c:otherwise>
        <div class="ew-lead-grid">
            <c:forEach var="l" items="${leads}">
                <article class="ew-card ew-lead-card">
                    <div class="ew-lead-cabecera">
                        <div>
                            <h2><c:out value="${l.nombre}"/></h2>
                            <p class="ew-texto-suave">
                                <c:out value="${l.telefono}"/> · Origen: <c:out value="${l.origen}"/>
                            </p>
                        </div>
                        <span class="ew-badge ${l.estado == 'CONVERTIDO' ? 'ew-badge-ok' : (l.estado == 'DESCARTADO' ? 'ew-badge-neutro' : 'ew-badge-aviso')}">
                            <c:out value="${l.estadoTexto}"/>
                        </span>
                    </div>
                    <div class="ew-etiquetas">
                        <span class="ew-badge ew-badge-suave">
                            Zona: <c:out value="${empty l.zona ? 'Sin zona' : l.zona}"/>
                        </span>
                        <span class="ew-badge ew-badge-suave">
                            Temp.: <c:out value="${empty l.temperatura ? 'Sin definir' : l.temperatura}"/>
                        </span>
                    </div>
                    <dl class="ew-datos ew-datos-compactos">
                        <div><dt>Último contacto</dt><dd><c:out value="${l.ultimoContactoTexto}"/></dd></div>
                        <div><dt>Responsable</dt>
                            <dd><c:out value="${empty l.nombreUsuario ? 'Sin asignar' : l.nombreUsuario}"/></dd>
                        </div>
                    </dl>
                    <div class="ew-acciones">
                        <a class="ew-btn ew-btn-outline ew-btn-sm" href="${ctx}/crm/editar?id=${l.idLead}">
                            Editar
                        </a>
                        <form method="post" action="${ctx}/crm/eliminar"
                              data-confirm="¿Eliminar el lead ${l.nombre}?">
                            <input type="hidden" name="idLead" value="${l.idLead}">
                            <button class="ew-btn ew-btn-peligro ew-btn-sm" type="submit">Eliminar</button>
                        </form>
                    </div>
                    <details class="ew-whatsapp-panel">
                        <summary>Contactar por WhatsApp</summary>
                        <form method="post" action="${ctx}/crm/contactar" target="_blank"
                              rel="noopener" class="ew-form">
                            <input type="hidden" name="idLead" value="${l.idLead}">
                            <div class="ew-field">
                                <label for="mensaje_${l.idLead}">Mensaje para <c:out value="${l.nombre}"/></label>
                                <textarea id="mensaje_${l.idLead}" name="mensaje" rows="3" maxlength="1000"
                                          required>Hola <c:out value="${l.nombre}"/>, gracias por tu interés en Fresitas. ¿Te gustaría conocer nuestro catálogo y hacer un pedido?</textarea>
                            </div>
                            <button class="ew-btn ew-btn-primary ew-btn-sm" type="submit">
                                Abrir WhatsApp y registrar contacto
                            </button>
                        </form>
                    </details>
                </article>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/comun/privado-footer.jspf" %>
