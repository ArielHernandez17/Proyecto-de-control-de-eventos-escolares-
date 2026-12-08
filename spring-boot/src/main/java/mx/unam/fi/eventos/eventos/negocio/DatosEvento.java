package mx.unam.fi.eventos.eventos.negocio;

import java.time.LocalDateTime;

/** Datos que captura el formulario; un id igual a cero significa evento nuevo. */
public record DatosEvento(int id, String titulo, String descripcion, String ubicacion, int categoriaId, int cupo,
                          LocalDateTime inicio, LocalDateTime fin) {
    public static DatosEvento vacio() {
        return new DatosEvento(0, "", "", "", 0, 0, null, null);
    }
}
