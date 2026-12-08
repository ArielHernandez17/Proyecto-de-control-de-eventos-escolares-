<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<h1>Mi perfil</h1>
<dl class="ficha">
    <dt>Nombre</dt><dd><c:out value="${u.nombre} ${u.apellidos}"/></dd>
    <dt>Correo</dt><dd><c:out value="${u.correo}"/></dd>
    <dt>Rol</dt><dd>${u.rol}</dd>
</dl>
<section class="caja">
    <h2>Cambiar contraseña</h2>
    <form method="post" action="${base}/perfil"><input type="hidden" name="_csrf" value="${sessionScope.csrf}">
        <label>Contraseña actual <input type="password" name="actual" required></label>
        <label>Nueva contraseña <input type="password" name="nueva" minlength="8" maxlength="72" required></label>
        <button>Actualizar</button>
    </form>
</section>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
