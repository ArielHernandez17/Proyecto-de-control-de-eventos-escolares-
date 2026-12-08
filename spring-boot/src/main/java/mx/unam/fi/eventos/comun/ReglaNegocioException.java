package mx.unam.fi.eventos.comun;

/** Error esperado cuyo mensaje puede mostrarse al usuario. */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
