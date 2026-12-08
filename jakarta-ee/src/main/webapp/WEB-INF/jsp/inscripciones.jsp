<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<h1>Mis inscripciones</h1>
<div class="tabla"><table>
    <thead><tr><th>Evento</th><th>Fecha del evento</th><th>Estado</th><th>Asistencia</th><th></th></tr></thead>
    <tbody>
    <c:forEach var="i" items="${inscripciones}">
        <tr>
            <td><a href="${base}/eventos?id=${i.eventoId}"><c:out value="${i.evento}"/></a></td>
            <td>${i.inicioEvento}</td>
            <td>${i.estado}</td>
            <td>${i.asistio ? 'Registrada' : '—'}</td>
            <td><c:if test="${i.confirmada and not i.asistio}">
                <form method="post" action="${base}/inscripciones"><input type="hidden" name="_csrf" value="${sessionScope.csrf}">
                    <input type="hidden" name="accion" value="cancelar">
                    <input type="hidden" name="id" value="${i.id}">
                    <button class="peligro">Cancelar</button>
                </form>
            </c:if></td>
        </tr>
    </c:forEach>
    <c:if test="${empty inscripciones}"><tr><td colspan="5">Aún no tiene inscripciones.</td></tr></c:if>
    </tbody>
</table></div>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
