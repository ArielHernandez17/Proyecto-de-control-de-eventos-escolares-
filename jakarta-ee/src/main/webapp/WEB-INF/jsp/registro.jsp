<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<section class="caja">
    <h1>Crear cuenta de participante</h1>
    <form method="post" action="${base}/registro"><input type="hidden" name="_csrf" value="${sessionScope.csrf}">
        <label>Nombre <input name="nombre" maxlength="80" required value="<c:out value='${param.nombre}'/>"></label>
        <label>Apellidos <input name="apellidos" maxlength="120" required value="<c:out value='${param.apellidos}'/>"></label>
        <label>Correo <input type="email" name="correo" maxlength="150" required value="<c:out value='${param.correo}'/>"></label>
        <label>Contraseña (mínimo 8) <input type="password" name="password" minlength="8" maxlength="72" required></label>
        <button>Registrarme</button>
    </form>
    <p><a href="${base}/login">Volver al inicio de sesión</a></p>
</section>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
