package mx.unam.fi.eventos.inscripciones;

/** Valores permitidos de {@code inscripcion.estado}; coinciden con la restricción CHECK de la base. */
public final class EstadoInscripcion {
    public static final String CONFIRMADA = "CONFIRMADA";
    public static final String CANCELADA = "CANCELADA";

    private EstadoInscripcion() {
    }
}
