<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<h1>Panel administrativo</h1>
<div class="tarjetas">
    <c:forEach var="d" items="${indicadores}">
        <div class="tarjeta indicador"><strong>${d.value}</strong><span>${d.key}</span></div>
    </c:forEach>
</div>
<h2>Actividad reciente</h2>
<div class="tabla"><table>
    <thead><tr><th>Fecha</th><th>Usuario</th><th>Acción</th><th>Registro</th></tr></thead>
    <tbody>
    <c:forEach var="a" items="${actividad}">
        <tr><td>${a[0]}</td><td><c:out value="${a[1]}"/></td><td>${a[2]}</td><td>${a[3]}</td></tr>
    </c:forEach>
    <c:if test="${empty actividad}"><tr><td colspan="4">Sin actividad todavía.</td></tr></c:if>
    </tbody>
</table></div>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
