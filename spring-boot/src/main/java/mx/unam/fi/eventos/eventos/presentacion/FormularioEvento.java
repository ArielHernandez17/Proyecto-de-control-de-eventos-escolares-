package mx.unam.fi.eventos.eventos.presentacion;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import mx.unam.fi.eventos.comun.Mensajes;
import mx.unam.fi.eventos.comun.ReglaNegocioException;
import mx.unam.fi.eventos.eventos.negocio.DatosEvento;

/**
 * Campos tal como llegan del formulario de eventos. Agrupa los parámetros de la petición en un solo objeto
 * y convierte a {@link DatosEvento} cuando los valores son válidos.
 */
public record FormularioEvento(Integer id, String titulo, String descripcion, String ubicacion,
                               Integer categoria, Integer cupo, String inicio, String fin) {

    /** Datos sin fechas; sirve para volver a mostrar el formulario cuando una fecha no es válida. */
    public DatosEvento sinFechas() {
        return new DatosEvento(Mensajes.numero(id), titulo, descripcion, ubicacion,
                Mensajes.numero(categoria), Mensajes.numero(cupo), null, null);
    }

    /** @throws ReglaNegocioException si alguna fecha no tiene formato válido */
    public DatosEvento aDatos() {
        DatosEvento base = sinFechas();
        return new DatosEvento(base.id(), base.titulo(), base.descripcion(), base.ubicacion(),
                base.categoriaId(), base.cupo(), fecha(inicio), fecha(fin));
    }

    private static LocalDateTime fecha(String valor) {
        try {
            return valor == null || valor.isBlank() ? null : LocalDateTime.parse(valor);
        } catch (DateTimeParseException e) {
            throw new ReglaNegocioException("La fecha no tiene un formato válido.");
        }
    }
}
