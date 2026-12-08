<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<section class="caja ancha">
    <h1>${evento.id == 0 ? 'Nuevo evento' : 'Editar evento'}</h1>
    <form method="post" action="${base}/gestion/eventos"><input type="hidden" name="_csrf" value="${sessionScope.csrf}">
        <input type="hidden" name="accion" value="guardar">
        <input type="hidden" name="id" value="${evento.id}">
        <label>Título <input name="titulo" maxlength="150" required value="<c:out value='${evento.titulo}'/>"></label>
        <label>Descripción <textarea name="descripcion" maxlength="1000" rows="4" required><c:out value="${evento.descripcion}"/></textarea></label>
        <label>Categoría
            <select name="categoria" required>
                <c:forEach var="c" items="${categorias}">
                    <option value="${c.id}" ${evento.categoriaId == c.id ? 'selected' : ''}><c:out value="${c.nombre}"/></option>
                </c:forEach>
            </select>
        </label>
        <label>Ubicación <input name="ubicacion" maxlength="150" required value="<c:out value='${evento.ubicacion}'/>"></label>
        <label>Inicio <input type="datetime-local" name="inicio" required value="${evento.inicioCampo}"></label>
        <label>Fin <input type="datetime-local" name="fin" required value="${evento.finCampo}"></label>
        <label>Cupo máximo <input type="number" name="cupo" min="1" required value="${evento.cupoMaximo > 0 ? evento.cupoMaximo : ''}"></label>
        <button>Guardar</button> <a href="${base}/gestion/eventos">Cancelar</a>
    </form>
</section>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
