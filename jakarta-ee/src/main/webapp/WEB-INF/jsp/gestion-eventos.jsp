<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<h1>Administración de eventos</h1>
<p><a class="boton" href="${base}/gestion/eventos?nuevo">Nuevo evento</a></p>
<form class="filtros" method="get"><input name="q" placeholder="Buscar" value="<c:out value='${param.q}'/>"><button>Buscar</button></form>
<div class="tabla"><table>
    <thead><tr><th>Evento</th><th>Inicio</th><th>Situación</th><th>Inscritos</th><th>Acciones</th></tr></thead>
    <tbody>
    <c:forEach var="e" items="${eventos}">
        <tr>
            <td><c:out value="${e.titulo}"/></td>
            <td>${e.inicioTexto}</td>
            <td>${e.situacion}</td>
            <td>${e.inscritos} / ${e.cupoMaximo}</td>
            <td><div class="acciones">
                <a href="${base}/gestion/participantes?evento=${e.id}">Participantes</a>
                <c:if test="${not e.cancelado}"><a href="${base}/gestion/eventos?editar=${e.id}">Editar</a></c:if>
                <c:if test="${not e.cancelado and not e.finalizado}">
                    <form method="post"><input type="hidden" name="_csrf" value="${sessionScope.csrf}"><input type="hidden" name="id" value="${e.id}">
                        <button name="accion" value="${e.publicado ? 'despublicar' : 'publicar'}">${e.publicado ? 'Despublicar' : 'Publicar'}</button>
                        <button name="accion" value="cancelar" class="peligro">Cancelar</button>
                    </form>
                </c:if>
                <c:if test="${e.inscritos == 0}">
                    <form method="post"><input type="hidden" name="_csrf" value="${sessionScope.csrf}"><input type="hidden" name="id" value="${e.id}">
                        <button name="accion" value="eliminar" class="peligro">Eliminar</button>
                    </form>
                </c:if>
            </div></td>
        </tr>
    </c:forEach>
    <c:if test="${empty eventos}"><tr><td colspan="5">No hay eventos.</td></tr></c:if>
    </tbody>
</table></div>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
