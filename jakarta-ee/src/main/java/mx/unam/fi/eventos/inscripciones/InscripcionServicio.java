package mx.unam.fi.eventos.inscripciones;

import mx.unam.fi.eventos.comun.Auditoria;
import mx.unam.fi.eventos.comun.BaseDatos;
import mx.unam.fi.eventos.comun.ReglaNegocioException;
import mx.unam.fi.eventos.comun.Validar;
import mx.unam.fi.eventos.eventos.Evento;
import mx.unam.fi.eventos.eventos.EventoDao;
import mx.unam.fi.eventos.eventos.EventoServicio;
import mx.unam.fi.eventos.usuarios.Rol;
import mx.unam.fi.eventos.usuarios.Usuario;

import java.util.List;
import java.util.Optional;

public class InscripcionServicio {
    private final InscripcionDao dao = new InscripcionDao();
    private final EventoDao eventos = new EventoDao();

    public void inscribir(int eventoId, Usuario usuario) {
        Validar.que(usuario.getRol() == Rol.PARTICIPANTE, "Solo los participantes pueden inscribirse.");
        BaseDatos.transaccion(con -> {
            eventos.bloquear(con, eventoId);
            Evento evento = eventos.porId(con, eventoId)
                    .orElseThrow(() -> new ReglaNegocioException("El evento no existe."));
            Validar.que(evento.isPublicado(), "El evento no admite inscripciones.");
            Validar.que(!evento.isIniciado(), "El evento ya comenzó.");
            Optional<Inscripcion> previa = dao.de(con, eventoId, usuario.getId());
            Validar.que(previa.isEmpty() || !previa.get().isConfirmada(), "Ya está inscrito en este evento.");
            Validar.que(evento.getDisponibles() > 0, "No quedan lugares disponibles.");
            int id;
            if (previa.isPresent()) {
                id = previa.get().getId();
                dao.reactivar(con, id);
            } else {
                id = dao.crear(con, eventoId, usuario.getId());
            }
            Auditoria.registrar(con, usuario.getId(), "INSCRIBIR", "inscripcion", id);
            return null;
        });
    }

    /** Puede cancelar el propio participante o quien administra el evento, antes de que inicie. */
    public void cancelar(int inscripcionId, Usuario usuario) {
        BaseDatos.transaccion(con -> {
            Inscripcion inscripcion = dao.porId(con, inscripcionId)
                    .orElseThrow(() -> new ReglaNegocioException("La inscripción no existe."));
            Evento evento = eventos.porId(con, inscripcion.getEventoId()).orElseThrow();
            Validar.que(inscripcion.getUsuarioId() == usuario.getId()
                    || EventoServicio.puedeAdministrar(usuario, evento), "No puede cancelar esta inscripción.");
            Validar.que(inscripcion.isConfirmada(), "La inscripción ya está cancelada.");
            Validar.que(!evento.isIniciado(), "No se puede cancelar después del inicio del evento.");
            dao.cancelar(con, inscripcionId);
            Auditoria.registrar(con, usuario.getId(), "CANCELAR_INSCRIPCION", "inscripcion", inscripcionId);
            return null;
        });
    }

    public List<Inscripcion> historial(Usuario usuario) {
        return BaseDatos.leer(con -> dao.buscar(con, usuario.getId(), 0, 0));
    }

    public List<Inscripcion> delEvento(int eventoId, Usuario usuario) {
        return BaseDatos.leer(con -> {
            Evento evento = eventos.porId(con, eventoId)
                    .orElseThrow(() -> new ReglaNegocioException("El evento no existe."));
            Validar.que(EventoServicio.puedeAdministrar(usuario, evento), "Solo puede consultar sus propios eventos.");
            return dao.buscar(con, 0, eventoId, 0);
        });
    }

    public Optional<Inscripcion> de(int eventoId, Usuario usuario) {
        return BaseDatos.leer(con -> dao.de(con, eventoId, usuario.getId()));
    }
}
