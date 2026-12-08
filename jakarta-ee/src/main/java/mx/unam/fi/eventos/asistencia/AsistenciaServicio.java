package mx.unam.fi.eventos.asistencia;

import mx.unam.fi.eventos.comun.Auditoria;
import mx.unam.fi.eventos.comun.BaseDatos;
import mx.unam.fi.eventos.comun.ReglaNegocioException;
import mx.unam.fi.eventos.comun.Validar;
import mx.unam.fi.eventos.eventos.Evento;
import mx.unam.fi.eventos.eventos.EventoDao;
import mx.unam.fi.eventos.eventos.EventoServicio;
import mx.unam.fi.eventos.inscripciones.Inscripcion;
import mx.unam.fi.eventos.inscripciones.InscripcionDao;
import mx.unam.fi.eventos.usuarios.Usuario;

public class AsistenciaServicio {
    private final AsistenciaDao dao = new AsistenciaDao();
    private final InscripcionDao inscripciones = new InscripcionDao();
    private final EventoDao eventos = new EventoDao();

    public void registrar(int inscripcionId, Usuario usuario) {
        BaseDatos.transaccion(con -> {
            Inscripcion inscripcion = inscripciones.porId(con, inscripcionId)
                    .orElseThrow(() -> new ReglaNegocioException("La inscripción no existe."));
            eventos.bloquear(con, inscripcion.getEventoId());
            Evento evento = eventos.porId(con, inscripcion.getEventoId()).orElseThrow();
            Validar.que(EventoServicio.puedeAdministrar(usuario, evento),
                    "Solo puede registrar asistencia en sus propios eventos.");
            Validar.que(!evento.isCancelado(), "El evento está cancelado.");
            Validar.que(evento.isIniciado(), "La asistencia se registra a partir del inicio del evento.");
            Validar.que(inscripcion.isConfirmada(), "La inscripción está cancelada.");
            Validar.que(!dao.existe(con, inscripcionId), "La asistencia ya estaba registrada.");
            dao.crear(con, inscripcionId, usuario.getId());
            Auditoria.registrar(con, usuario.getId(), "ASISTENCIA", "inscripcion", inscripcionId);
            return null;
        });
    }
}
