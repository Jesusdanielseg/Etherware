<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="codigo" value="${requestScope['jakarta.servlet.error.status_code']}"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Error <c:out value="${codigo}"/> | Fresitas</title>
    <link rel="stylesheet" href="${ctx}/assets/css/app.css">
</head>
<body class="ew-body ew-error-body">
<main class="ew-error-card">
    <span class="ew-marca-logo ew-marca-logo-grande" aria-hidden="true">F</span>
    <p class="ew-error-codigo">
        <c:choose>
            <c:when test="${not empty codigo}"><c:out value="${codigo}"/></c:when>
            <c:otherwise>Error</c:otherwise>
        </c:choose>
    </p>
    <h1>
        <c:choose>
            <c:when test="${codigo == 403}">Acceso no autorizado</c:when>
            <c:when test="${codigo == 404}">Página no encontrada</c:when>
            <c:when test="${codigo == 400}">Solicitud no válida</c:when>
            <c:otherwise>Ocurrió un problema</c:otherwise>
        </c:choose>
    </h1>
    <p class="ew-error-detalle">
        <c:choose>
            <c:when test="${not empty requestScope['jakarta.servlet.error.message']}">
                <c:out value="${requestScope['jakarta.servlet.error.message']}"/>
            </c:when>
            <c:when test="${codigo == 403}">
                Tu rol no tiene permisos para acceder a esta sección.
            </c:when>
            <c:when test="${codigo == 404}">
                La dirección solicitada no existe o fue movida.
            </c:when>
            <c:otherwise>
                No fue posible completar la solicitud. Intenta nuevamente desde el panel.
            </c:otherwise>
        </c:choose>
    </p>
    <div class="ew-error-acciones">
        <a class="ew-btn ew-btn-primary" href="${ctx}/catalogo">Ir al catálogo</a>
        <a class="ew-btn ew-btn-outline" href="${ctx}/login">Iniciar sesión</a>
    </div>
</main>
</body>
</html>
