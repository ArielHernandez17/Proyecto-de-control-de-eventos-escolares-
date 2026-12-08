<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<h1>Cartelera de eventos</h1>
<form class="filtros" method="get" action="${base}/eventos">
    <input name="q" placeholder="Buscar por título o lugar" value="<c:out value='${param.q}'/>">
    <select name="categoria">
        <option value="">Todas las categorías</option>
        <c:forEach var="c" items="${categorias}">
            <option value="${c.id}" ${param.categoria == c.id.toString() ? 'selected' : ''}><c:out value="${c.nombre}"/></option>
        </c:forEach>
    </select>
    <label class="linea"><input type="checkbox" name="proximos" ${not empty param.proximos ? 'checked' : ''}> Solo próximos</label>
    <button>Filtrar</button>
</form>
<c:if test="${empty eventos}"><p>No hay eventos que coincidan.</p></c:if>
<div class="tarjetas">
    <c:forEach var="e" items="${eventos}">
        <article class="tarjeta">
            <span class="categoria"><c:out value="${e.categoria}"/></span>
            <h2><a href="${base}/eventos?id=${e.id}"><c:out value="${e.titulo}"/></a></h2>
            <p>${e.inicioTexto}<br><c:out value="${e.ubicacion}"/></p>
            <p><span class="estado ${e.situacion == 'Disponible' ? 'si' : 'no'}">${e.situacion}</span>
                ${e.disponibles} de ${e.cupoMaximo} lugares</p>
            <progress value="${e.inscritos}" max="${e.cupoMaximo}"></progress>
        </article>
    </c:forEach>
</div>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
