package mx.unam.fi.eventos.reportes.negocio;

import java.util.List;
import mx.unam.fi.eventos.eventos.negocio.EventoServicio;
import mx.unam.fi.eventos.inscripciones.persistencia.Inscripcion;
import mx.unam.fi.eventos.inscripciones.persistencia.InscripcionRepository;
import mx.unam.fi.eventos.usuarios.persistencia.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ReporteServicio {
    private final EventoServicio eventos;
    private final InscripcionRepository inscripciones;

    public ReporteServicio(EventoServicio eventos, InscripcionRepository inscripciones) {
        this.eventos = eventos;
        this.inscripciones = inscripciones;
    }

    /** Un organizador solo obtiene datos de sus propios eventos. */
    public Reporte generar(String tipo, int eventoId, Usuario usuario) {
        int organizador = usuario.isAdministrador() ? 0 : usuario.getId();
        return switch (tipo) {
            case "participantes" -> new Reporte(List.of("Participante", "Correo", "Evento"),
                    inscritos(eventoId, organizador).stream().filter(Inscripcion::isConfirmada)
                            .map(i -> List.of(i.getUsuario().getNombreCompleto(), i.getUsuario().getCorreo(),
                                    i.getEvento().getTitulo())).toList());
            case "inscripciones" -> new Reporte(List.of("Evento", "Participante", "Estado", "Fecha de inscripción"),
                    inscritos(eventoId, organizador).stream()
                            .map(i -> List.of(i.getEvento().getTitulo(), i.getUsuario().getNombreCompleto(),
                                    i.getEstado(), i.getFecha())).toList());
            case "asistencia" -> new Reporte(List.of("Evento", "Participante", "Asistió"),
                    inscritos(eventoId, organizador).stream().filter(Inscripcion::isConfirmada)
                            .map(i -> List.of(i.getEvento().getTitulo(), i.getUsuario().getNombreCompleto(),
                                    i.isAsistio() ? "Sí" : "No")).toList());
            default -> new Reporte(List.of("Evento", "Categoría", "Inicio", "Ubicación", "Situación", "Inscritos", "Cupo"),
                    eventos.buscar("", 0, false, false, organizador).stream()
                            .filter(e -> eventoId == 0 || e.getId() == eventoId)
                            .map(e -> List.of(e.getTitulo(), e.getCategoria().getNombre(), e.getInicioTexto(),
                                    e.getUbicacion(), e.getSituacion(), String.valueOf(e.getInscritos()),
                                    String.valueOf(e.getCupoMaximo()))).toList());
        };
    }

    private List<Inscripcion> inscritos(int eventoId, int organizador) {
        return inscripciones.buscar(0, eventoId, organizador);
    }
}
