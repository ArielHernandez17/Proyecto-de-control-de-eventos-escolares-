package mx.unam.fi.eventos.reportes;

import mx.unam.fi.eventos.comun.BaseDatos;
import mx.unam.fi.eventos.eventos.EventoDao;
import mx.unam.fi.eventos.eventos.FiltroEventos;
import mx.unam.fi.eventos.inscripciones.Inscripcion;
import mx.unam.fi.eventos.inscripciones.InscripcionDao;
import mx.unam.fi.eventos.usuarios.Usuario;

import java.util.List;

public class ReporteServicio {
    private final EventoDao eventos = new EventoDao();
    private final InscripcionDao inscripciones = new InscripcionDao();

    /** Un organizador solo obtiene datos de sus propios eventos. */
    public Reporte generar(String tipo, int eventoId, Usuario usuario) {
        int organizador = usuario.isAdministrador() ? 0 : usuario.getId();
        return switch (tipo) {
            case "participantes" -> new Reporte(List.of("Participante", "Correo", "Evento"),
                    inscritos(eventoId, organizador).stream().filter(Inscripcion::isConfirmada)
                            .map(i -> List.of(i.getParticipante(), i.getCorreo(), i.getEvento())).toList());
            case "inscripciones" -> new Reporte(List.of("Evento", "Participante", "Estado", "Fecha de inscripción"),
                    inscritos(eventoId, organizador).stream()
                            .map(i -> List.of(i.getEvento(), i.getParticipante(), i.getEstado(), i.getFecha())).toList());
            case "asistencia" -> new Reporte(List.of("Evento", "Participante", "Asistió"),
                    inscritos(eventoId, organizador).stream().filter(Inscripcion::isConfirmada)
                            .map(i -> List.of(i.getEvento(), i.getParticipante(), i.isAsistio() ? "Sí" : "No")).toList());
            default -> new Reporte(List.of("Evento", "Categoría", "Inicio", "Ubicación", "Situación", "Inscritos", "Cupo"),
                    BaseDatos.leer(con -> eventos.buscar(con, new FiltroEventos(null, 0, false, false, organizador)))
                            .stream().filter(e -> eventoId == 0 || e.getId() == eventoId)
                            .map(e -> List.of(e.getTitulo(), e.getCategoria(), e.getInicioTexto(), e.getUbicacion(),
                                    e.getSituacion(), String.valueOf(e.getInscritos()),
                                    String.valueOf(e.getCupoMaximo()))).toList());
        };
    }

    private List<Inscripcion> inscritos(int eventoId, int organizadorId) {
        return BaseDatos.leer(con -> inscripciones.buscar(con, 0, eventoId, organizadorId));
    }
}
