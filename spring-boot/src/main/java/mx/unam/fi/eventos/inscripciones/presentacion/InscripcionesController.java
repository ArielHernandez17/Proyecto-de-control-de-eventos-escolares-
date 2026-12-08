package mx.unam.fi.eventos.inscripciones.presentacion;

import mx.unam.fi.eventos.comun.Mensajes;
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
public class InscripcionesController {
    private final InscripcionServicio servicio;

    public InscripcionesController(InscripcionServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/inscripciones")
    public String historial(@AuthenticationPrincipal UsuarioPrincipal principal, Model modelo) {
        modelo.addAttribute("inscripciones", servicio.historial(principal.usuario()));
        return "inscripciones";
    }

    @PostMapping("/inscripciones")
    public String operar(@AuthenticationPrincipal UsuarioPrincipal principal,
                         @RequestParam(name = "accion", required = false) String accion,
                         @RequestParam(name = "id", required = false) Integer id,
                         @RequestParam(name = "evento", required = false) Integer evento,
                         RedirectAttributes atributos) {
        if ("cancelar".equals(accion)) {
            return Mensajes.operar(atributos, "/inscripciones", "Inscripción cancelada.",
                    () -> servicio.cancelar(Mensajes.numero(id), principal.usuario()));
        }
        return Mensajes.operar(atributos, "/inscripciones", "Inscripción confirmada.",
                () -> servicio.inscribir(Mensajes.numero(evento), principal.usuario()));
    }
}
