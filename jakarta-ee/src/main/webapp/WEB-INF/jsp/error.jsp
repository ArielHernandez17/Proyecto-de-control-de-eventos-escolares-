<%@ page isErrorPage="true" %>
<!DOCTYPE html>
<html lang="es">
<head><meta charset="UTF-8"><title>Aviso</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/estilos.css"></head>
<body><main><section class="caja">
    <h1>${pageContext.errorData.statusCode == 403 ? 'Acceso denegado' : pageContext.errorData.statusCode == 404 ? 'Página no encontrada' : 'Ocurrió un error'}</h1>
    <p>No fue posible completar la solicitud (código ${pageContext.errorData.statusCode}).</p>
    <p><a href="${pageContext.request.contextPath}/eventos">Volver al inicio</a></p>
</section></main></body></html>
