<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Iniciar sesión | Fresitas</title>
    <link rel="stylesheet" href="${ctx}/assets/css/app.css">
</head>
<body class="ew-body ew-login-body">
<main class="ew-login-wrap">
    <section class="ew-login-card" aria-label="Inicio de sesión">
        <div class="ew-login-marca">
            <span class="ew-marca-logo ew-marca-logo-grande" aria-hidden="true">F</span>
            <div>
                <h1>Fresitas</h1>
                <p>Portal interno de gestión</p>
            </div>
        </div>

        <c:if test="${not empty error}">
            <div class="ew-alert ew-alert-error" role="alert"><c:out value="${error}"/></div>
        </c:if>
        <c:if test="${not empty mensaje}">
            <div class="ew-alert ew-alert-info" role="status"><c:out value="${mensaje}"/></div>
        </c:if>

        <form method="post" action="${ctx}/login" class="ew-form" novalidate>
            <div class="ew-field">
                <label for="email">Correo electrónico</label>
                <input id="email" name="email" type="email" maxlength="120" autocomplete="username"
                       required value="<c:out value='${email}'/>" placeholder="correo@fresitas.local">
            </div>
            <div class="ew-field">
                <label for="password">Contraseña</label>
                <input id="password" name="password" type="password" maxlength="72"
                       autocomplete="current-password" required placeholder="Tu contraseña">
            </div>
            <button type="submit" class="ew-btn ew-btn-primary ew-btn-bloque">Ingresar</button>
        </form>

        <div class="ew-login-pie">
            <a href="${ctx}/catalogo">← Volver al catálogo público</a>
            <p>Sesión con control de acceso por rol. Máximo 20 minutos de inactividad.</p>
        </div>
    </section>
</main>
<script src="${ctx}/assets/js/app.js"></script>
</body>
</html>
