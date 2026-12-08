package mx.unam.fi.eventos.asistencia.presentacion;

import mx.unam.fi.eventos.asistencia.negocio.AsistenciaServicio;
import mx.unam.fi.eventos.comun.Mensajes;
import mx.unam.fi.eventos.eventos.negocio.EventoServicio;
import mx.unam.fi.eventos.inscripciones.negocio.InscripcionServicio;
import mx.unam.fi.eventos.seguridad.UsuarioPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ParticipantesController {
    private final EventoServicio eventos;
    private final InscripcionServicio inscripciones;
    private final AsistenciaServicio asistencia;

    public ParticipantesController(EventoServicio eventos, InscripcionServicio inscripciones,
                                   AsistenciaServicio asistencia) {
        this.eventos = eventos;
        this.inscripciones = inscripciones;
        this.asistencia = asistencia;
    }

    @GetMapping("/gestion/participantes")
    public String listar(@AuthenticationPrincipal UsuarioPrincipal principal, @RequestParam("evento") int evento,
                         Model modelo) {
        modelo.addAttribute("evento", eventos.paraAdministrar(evento, principal.usuario()));
        modelo.addAttribute("inscripciones", inscripciones.delEvento(evento, principal.usuario()));
        return "participantes";
    }

    @PostMapping("/gestion/participantes")
    public String operar(@AuthenticationPrincipal UsuarioPrincipal principal, @RequestParam("evento") int evento,
                         @RequestParam("id") int id, @RequestParam("accion") String accion,
                         RedirectAttributes atributos) {
        String destino = "/gestion/participantes?evento=" + evento;
        if ("cancelar".equals(accion)) {
            return Mensajes.operar(atributos, destino, "Inscripción cancelada.",
                    () -> inscripciones.cancelar(id, principal.usuario()));
        }
        return Mensajes.operar(atributos, destino, "Asistencia registrada.",
                () -> asistencia.registrar(id, principal.usuario()));
    }
}
