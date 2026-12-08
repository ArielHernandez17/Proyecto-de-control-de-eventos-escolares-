package mx.unam.fi.eventos.asistencia.negocio;

import mx.unam.fi.eventos.administracion.negocio.AuditoriaServicio;
import mx.unam.fi.eventos.asistencia.persistencia.Asistencia;
import mx.unam.fi.eventos.asistencia.persistencia.AsistenciaRepository;
import mx.unam.fi.eventos.comun.ReglaNegocioException;
import mx.unam.fi.eventos.comun.Validar;
import mx.unam.fi.eventos.eventos.negocio.EventoServicio;
import mx.unam.fi.eventos.eventos.persistencia.Evento;
import mx.unam.fi.eventos.eventos.persistencia.EventoRepository;
import mx.unam.fi.eventos.inscripciones.persistencia.Inscripcion;
import mx.unam.fi.eventos.inscripciones.persistencia.InscripcionRepository;
import mx.unam.fi.eventos.usuarios.persistencia.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(isolation = Isolation.READ_COMMITTED)
public class AsistenciaServicio {
    private final AsistenciaRepository asistencias;
    private final InscripcionRepository inscripciones;
    private final EventoRepository eventos;
    private final AuditoriaServicio auditoria;

    public AsistenciaServicio(AsistenciaRepository asistencias, InscripcionRepository inscripciones,
                              EventoRepository eventos, AuditoriaServicio auditoria) {
        this.asistencias = asistencias;
        this.inscripciones = inscripciones;
        this.eventos = eventos;
        this.auditoria = auditoria;
    }

    public void registrar(int inscripcionId, Usuario usuario) {
        Inscripcion inscripcion = inscripciones.findById(inscripcionId)
                .orElseThrow(() -> new ReglaNegocioException("La inscripción no existe."));
        Evento evento = inscripcion.getEvento();
        eventos.bloquear(evento.getId());
        Validar.que(EventoServicio.puedeAdministrar(usuario, evento),
                "Solo puede registrar asistencia en sus propios eventos.");
        Validar.que(!evento.isCancelado(), "El evento está cancelado.");
        Validar.que(evento.isIniciado(), "La asistencia se registra a partir del inicio del evento.");
        Validar.que(inscripcion.isConfirmada(), "La inscripción está cancelada.");
        Validar.que(asistencias.countByInscripcionId(inscripcionId) == 0, "La asistencia ya estaba registrada.");
        asistencias.save(new Asistencia(inscripcion, usuario));
        auditoria.registrar(usuario, "ASISTENCIA", "inscripcion", inscripcionId);
    }
}
