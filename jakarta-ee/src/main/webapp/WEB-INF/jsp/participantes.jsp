<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<h1>Participantes: <c:out value="${evento.titulo}"/></h1>
<p>${evento.inicioTexto} · ${evento.inscritos} inscritos de ${evento.cupoMaximo}</p>
<c:if test="${not evento.iniciado}"><p>La asistencia se habilita cuando inicia el evento.</p></c:if>
<div class="tabla"><table>
    <thead><tr><th>Participante</th><th>Correo</th><th>Estado</th><th>Asistencia</th><th></th></tr></thead>
    <tbody>
    <c:forEach var="i" items="${inscripciones}">
        <tr>
            <td><c:out value="${i.participante}"/></td>
            <td><c:out value="${i.correo}"/></td>
            <td>${i.estado}</td>
            <td>${i.asistio ? 'Asistió' : 'Sin registro'}</td>
            <td><c:if test="${i.confirmada and not i.asistio and not evento.cancelado}">
                <form method="post"><input type="hidden" name="_csrf" value="${sessionScope.csrf}">
                    <input type="hidden" name="evento" value="${evento.id}">
                    <input type="hidden" name="id" value="${i.id}">
                    <c:choose>
                        <c:when test="${evento.iniciado}"><button name="accion" value="asistencia">Registrar asistencia</button></c:when>
                        <c:otherwise><button name="accion" value="cancelar" class="peligro">Cancelar inscripción</button></c:otherwise>
                    </c:choose>
                </form>
            </c:if></td>
        </tr>
    </c:forEach>
    <c:if test="${empty inscripciones}"><tr><td colspan="5">Sin inscripciones.</td></tr></c:if>
    </tbody>
</table></div>
<p><a href="${base}/gestion/reportes?tipo=asistencia&amp;evento=${evento.id}">Reporte de asistencia</a></p>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
