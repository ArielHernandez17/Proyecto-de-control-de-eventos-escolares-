package mx.unam.fi.eventos.eventos;

/** Criterios de búsqueda. Los valores nulos o cero significan "sin filtrar". */
public record FiltroEventos(String texto, int categoriaId, boolean soloProximos, boolean soloPublicados,
                            int organizadorId) {
}
