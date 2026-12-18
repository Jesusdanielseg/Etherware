<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tituloPagina" value="Usuarios" scope="request"/>
<c:set var="seccionActiva" value="usuarios" scope="request"/>
<%@ include file="/WEB-INF/views/comun/privado-header.jspf" %>

<div class="ew-pagina-cabecera">
    <div>
        <p class="ew-eyebrow">Seguridad y accesos</p>
        <h1>Usuarios internos</h1>
        <p class="ew-texto-suave">
            Administra cuentas y roles. Los clientes del catálogo no son usuarios internos.
        </p>
    </div>
    <a class="ew-btn ew-btn-primary" href="${ctx}/usuarios/nuevo">Nuevo usuario</a>
</div>

<section class="ew-card">
    <c:choose>
        <c:when test="${empty usuarios}">
            <p class="ew-texto-suave">No hay usuarios registrados.</p>
        </c:when>
        <c:otherwise>
            <div class="ew-table-wrap">
                <table class="ew-table">
                    <thead>
                    <tr>
                        <th>Nombre</th>
                        <th>Correo electrónico</th>
                        <th>Rol</th>
                        <th>Estado</th>
                        <th>Acciones</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="u" items="${usuarios}">
                        <tr>
                            <td>
                                <strong><c:out value="${u.nombre}"/></strong>
                                <c:if test="${u.idUsuario == usr.idUsuario}">
                                    <span class="ew-badge ew-badge-suave">Tú</span>
                                </c:if>
                            </td>
                            <td><c:out value="${u.email}"/></td>
                            <td><c:out value="${u.nombreRol}"/></td>
                            <td>
                                <span class="ew-badge ${u.activo ? 'ew-badge-ok' : 'ew-badge-neutro'}">
                                    <c:out value="${u.activo ? 'Activo' : 'Inactivo'}"/>
                                </span>
                            </td>
                            <td>
                                <div class="ew-acciones-fila">
                                    <a class="ew-btn ew-btn-outline ew-btn-sm"
                                       href="${ctx}/usuarios/editar?id=${u.idUsuario}">Editar</a>
                                    <form method="post" action="${ctx}/usuarios/estado"
                                          data-confirm="${u.activo ? '¿Desactivar este usuario?' : '¿Activar este usuario?'}">
                                        <input type="hidden" name="idUsuario" value="${u.idUsuario}">
                                        <input type="hidden" name="activo" value="${u.activo ? '0' : '1'}">
                                        <button class="ew-btn ew-btn-sm ${u.activo ? 'ew-btn-peligro' : 'ew-btn-outline'}"
                                                type="submit">
                                            <c:out value="${u.activo ? 'Desactivar' : 'Activar'}"/>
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

<%@ include file="/WEB-INF/views/comun/privado-footer.jspf" %>
