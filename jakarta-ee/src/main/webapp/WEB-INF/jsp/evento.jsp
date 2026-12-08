<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<span class="categoria"><c:out value="${evento.categoria}"/></span>
<h1><c:out value="${evento.titulo}"/></h1>
<p><c:out value="${evento.descripcion}"/></p>
<dl class="ficha">
    <dt>Inicio</dt><dd>${evento.inicioTexto}</dd>
    <dt>Fin</dt><dd>${evento.finTexto}</dd>
    <dt>Ubicación</dt><dd><c:out value="${evento.ubicacion}"/></dd>
    <dt>Organiza</dt><dd><c:out value="${evento.organizador}"/></dd>
    <dt>Disponibilidad</dt><dd>${evento.disponibles} de ${evento.cupoMaximo} lugares</dd>
    <dt>Situación</dt><dd>${evento.situacion}</dd>
</dl>
<c:if test="${u.rol == 'PARTICIPANTE'}">
    <c:choose>
        <c:when test="${not empty inscripcion and inscripcion.confirmada}">
            <p class="aviso ok">Ya está inscrito en este evento.</p>
        </c:when>
        <c:when test="${evento.publicado and not evento.iniciado and evento.disponibles > 0}">
            <form method="post" action="${base}/inscripciones"><input type="hidden" name="_csrf" value="${sessionScope.csrf}">
                <input type="hidden" name="evento" value="${evento.id}">
                <button>Inscribirme</button>
            </form>
        </c:when>
        <c:otherwise><p>Las inscripciones no están disponibles.</p></c:otherwise>
    </c:choose>
</c:if>
<p><a href="${base}/eventos">Volver a la cartelera</a></p>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
