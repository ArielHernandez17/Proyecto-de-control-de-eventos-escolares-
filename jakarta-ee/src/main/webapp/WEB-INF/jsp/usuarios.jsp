<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<h1>Usuarios</h1>
<div class="tabla"><table>
    <thead><tr><th>Nombre</th><th>Correo</th><th>Rol y estado</th></tr></thead>
    <tbody>
    <c:forEach var="x" items="${usuarios}">
        <tr>
            <td><c:out value="${x.nombre} ${x.apellidos}"/></td>
            <td><c:out value="${x.correo}"/></td>
            <td><c:choose>
                <c:when test="${x.id == u.id}">${x.rol} (su cuenta)</c:when>
                <c:otherwise>
                    <form method="post" class="filtros"><input type="hidden" name="_csrf" value="${sessionScope.csrf}">
                        <input type="hidden" name="id" value="${x.id}">
                        <select name="rol"><c:forEach var="r" items="${roles}">
                            <option ${x.rol == r ? 'selected' : ''}>${r}</option>
                        </c:forEach></select>
                        <label class="linea"><input type="checkbox" name="activo" ${x.activo ? 'checked' : ''}> Activo</label>
                        <button>Guardar</button>
                    </form>
                </c:otherwise>
            </c:choose></td>
        </tr>
    </c:forEach>
    </tbody>
</table></div>
<section class="caja">
    <h2>Nueva cuenta</h2>
    <form method="post"><input type="hidden" name="_csrf" value="${sessionScope.csrf}">
        <input type="hidden" name="accion" value="crear">
        <label>Nombre <input name="nombre" maxlength="80" required></label>
        <label>Apellidos <input name="apellidos" maxlength="120" required></label>
        <label>Correo <input type="email" name="correo" maxlength="150" required></label>
        <label>Contraseña inicial <input type="password" name="password" minlength="8" maxlength="72" required></label>
        <label>Rol <select name="rol"><c:forEach var="r" items="${roles}"><option>${r}</option></c:forEach></select></label>
        <button>Crear</button>
    </form>
</section>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
