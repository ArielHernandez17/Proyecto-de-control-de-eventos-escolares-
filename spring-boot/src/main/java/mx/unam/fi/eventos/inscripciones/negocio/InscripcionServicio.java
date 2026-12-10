package mx.unam.fi.eventos.inscripciones.negocio;

import java.util.List;
import java.util.Optional;
import mx.unam.fi.eventos.administracion.negocio.AuditoriaServicio;
import mx.unam.fi.eventos.comun.ReglaNegocioException;
import mx.unam.fi.eventos.comun.Validar;
import mx.unam.fi.eventos.eventos.negocio.EventoServicio;
import mx.unam.fi.eventos.eventos.persistencia.Evento;
import mx.unam.fi.eventos.eventos.persistencia.EventoRepository;
import mx.unam.fi.eventos.inscripciones.persistencia.Inscripcion;
import mx.unam.fi.eventos.inscripciones.persistencia.EstadoInscripcion;
import mx.unam.fi.eventos.inscripciones.persistencia.InscripcionRepository;
import mx.unam.fi.eventos.usuarios.persistencia.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(isolation = Isolation.READ_COMMITTED)
public class InscripcionServicio {
    private final InscripcionRepository inscripciones;
    private final EventoRepository eventos;
    private final AuditoriaServicio auditoria;

    public InscripcionServicio(InscripcionRepository inscripciones, EventoRepository eventos,
                               AuditoriaServicio auditoria) {
        this.inscripciones = inscripciones;
        this.eventos = eventos;
        this.auditoria = auditoria;
    }

    public void inscribir(int eventoId, Usuario usuario) {
        Validar.que(usuario.isParticipante(), "Solo los participantes pueden inscribirse.");
        eventos.bloquear(eventoId);
        Evento evento = evento(eventoId);
        Validar.que(evento.isPublicado(), "El evento no admite inscripciones.");
        Validar.que(!evento.isIniciado(), "El evento ya comenzó.");
        Optional<Inscripcion> previa = inscripciones.findByEventoIdAndUsuarioId(eventoId, usuario.getId());
        Validar.que(previa.isEmpty() || !previa.get().isConfirmada(), "Ya está inscrito en este evento.");
        Validar.que(inscripciones.countByEventoIdAndEstado(eventoId, EstadoInscripcion.CONFIRMADA) < evento.getCupoMaximo(),
                "No quedan lugares disponibles.");
        Inscripcion inscripcion = previa.orElseGet(() -> new Inscripcion(evento, usuario));
        inscripcion.reactivar();
        Inscripcion guardada = inscripciones.save(inscripcion);
        auditoria.registrar(usuario, "INSCRIBIR", "inscripcion", guardada.getId());
    }

    /** Puede cancelar el propio participante o quien administra el evento, antes de que inicie. */
    public void cancelar(int inscripcionId, Usuario usuario) {
        Inscripcion inscripcion = inscripciones.findById(inscripcionId)
                .orElseThrow(() -> new ReglaNegocioException("La inscripción no existe."));
        Validar.que(inscripcion.getUsuario().getId().equals(usuario.getId())
                || EventoServicio.puedeAdministrar(usuario, inscripcion.getEvento()),
                "No puede cancelar esta inscripción.");
        Validar.que(inscripcion.isConfirmada(), "La inscripción ya está cancelada.");
        Validar.que(!inscripcion.getEvento().isIniciado(), "No se puede cancelar después del inicio del evento.");
        inscripcion.cancelar();
        auditoria.registrar(usuario, "CANCELAR_INSCRIPCION", "inscripcion", inscripcionId);
    }

    @Transactional(readOnly = true)
    public List<Inscripcion> historial(Usuario usuario) {
        return inscripciones.buscar(usuario.getId(), 0, 0);
    }

    @Transactional(readOnly = true)
    public List<Inscripcion> delEvento(int eventoId, Usuario usuario) {
        Validar.que(EventoServicio.puedeAdministrar(usuario, evento(eventoId)),
                "Solo puede consultar sus propios eventos.");
        return inscripciones.buscar(0, eventoId, 0);
    }

    @Transactional(readOnly = true)
    public Optional<Inscripcion> de(int eventoId, Usuario usuario) {
        return inscripciones.findByEventoIdAndUsuarioId(eventoId, usuario.getId());
    }

    private Evento evento(int id) {
        return eventos.findById(id).orElseThrow(() -> new ReglaNegocioException("El evento no existe."));
    }
}
