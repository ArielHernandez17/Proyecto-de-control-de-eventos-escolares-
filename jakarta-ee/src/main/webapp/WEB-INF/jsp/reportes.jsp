<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<h1>Reportes</h1>
<form class="filtros" method="get">
    <select name="tipo">
        <c:forTokens var="t" items="eventos,participantes,inscripciones,asistencia" delims=",">
            <option value="${t}" ${tipo == t ? 'selected' : ''}>${t}</option>
        </c:forTokens>
    </select>
    <select name="evento">
        <option value="">Todos los eventos</option>
        <c:forEach var="e" items="${eventos}">
            <option value="${e.id}" ${param.evento == e.id.toString() ? 'selected' : ''}><c:out value="${e.titulo}"/></option>
        </c:forEach>
    </select>
    <button>Consultar</button>
    <button name="formato" value="csv">Exportar CSV</button>
</form>
<div class="tabla"><table>
    <thead><tr><c:forEach var="h" items="${reporte.encabezados}"><th><c:out value="${h}"/></th></c:forEach></tr></thead>
    <tbody>
    <c:forEach var="fila" items="${reporte.filas}">
        <tr><c:forEach var="celda" items="${fila}"><td><c:out value="${celda}"/></td></c:forEach></tr>
    </c:forEach>
    </tbody>
</table></div>
<c:if test="${empty reporte.filas}"><p>Sin resultados.</p></c:if>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
