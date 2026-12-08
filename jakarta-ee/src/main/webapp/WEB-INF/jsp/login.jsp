<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<section class="caja">
    <h1>Iniciar sesión</h1>
    <form method="post" action="${base}/login"><input type="hidden" name="_csrf" value="${sessionScope.csrf}">
        <label>Correo <input type="email" name="correo" required autofocus></label>
        <label>Contraseña <input type="password" name="password" required></label>
        <button>Entrar</button>
    </form>
    <p>¿No tiene cuenta? <a href="${base}/registro">Regístrese como participante</a>.</p>
</section>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
