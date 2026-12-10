package mx.unam.fi.eventos.administracion.negocio;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import mx.unam.fi.eventos.administracion.persistencia.Auditoria;
import mx.unam.fi.eventos.administracion.persistencia.AuditoriaRepository;
import mx.unam.fi.eventos.asistencia.persistencia.AsistenciaRepository;
import mx.unam.fi.eventos.eventos.persistencia.EstadoEvento;
import mx.unam.fi.eventos.eventos.persistencia.EventoRepository;
import mx.unam.fi.eventos.inscripciones.persistencia.EstadoInscripcion;
import mx.unam.fi.eventos.inscripciones.persistencia.InscripcionRepository;
import mx.unam.fi.eventos.usuarios.persistencia.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PanelServicio {
    private final UsuarioRepository usuarios;
    private final EventoRepository eventos;
    private final InscripcionRepository inscripciones;
    private final AsistenciaRepository asistencias;
    private final AuditoriaRepository auditoria;

    public PanelServicio(UsuarioRepository usuarios, EventoRepository eventos, InscripcionRepository inscripciones,
                         AsistenciaRepository asistencias, AuditoriaRepository auditoria) {
        this.usuarios = usuarios;
        this.eventos = eventos;
        this.inscripciones = inscripciones;
        this.asistencias = asistencias;
        this.auditoria = auditoria;
    }

    public Map<String, Object> indicadores() {
        LocalDateTime ahora = LocalDateTime.now();
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("Usuarios", usuarios.count());
        datos.put("Eventos", eventos.count());
        datos.put("Publicados", eventos.countByEstado(EstadoEvento.PUBLICADO));
        datos.put("Próximos", eventos.countByEstadoAndInicioAfter(EstadoEvento.PUBLICADO, ahora));
        datos.put("Finalizados", eventos.countByEstadoAndFinBefore(EstadoEvento.PUBLICADO, ahora));
        datos.put("Inscripciones activas", inscripciones.countByEstado(EstadoInscripcion.CONFIRMADA));
        datos.put("Asistencias", asistencias.count());
        long esperados = inscripciones.esperados(ahora);
        long asistieron = asistencias.enEventosPublicados();
        datos.put("Tasa de asistencia", esperados == 0 ? "Sin datos" : (asistieron * 100 / esperados) + " %");
        return datos;
    }

    public List<Auditoria> actividadReciente() {
        return auditoria.findTop15ByOrderByIdDesc();
    }
}
