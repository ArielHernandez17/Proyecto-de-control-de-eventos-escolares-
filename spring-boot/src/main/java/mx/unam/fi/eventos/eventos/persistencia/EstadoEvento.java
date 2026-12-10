package mx.unam.fi.eventos.eventos.persistencia;

/** Valores permitidos de {@code evento.estado}; coinciden con la restricción CHECK de la base. */
public final class EstadoEvento {
    public static final String BORRADOR = "BORRADOR";
    public static final String PUBLICADO = "PUBLICADO";
    public static final String CANCELADO = "CANCELADO";

    private EstadoEvento() {
    }
}
