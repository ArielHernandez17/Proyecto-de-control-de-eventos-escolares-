package mx.unam.fi.eventos.eventos.presentacion;

import mx.unam.fi.eventos.comun.Mensajes;
import mx.unam.fi.eventos.eventos.negocio.EventoServicio;
import mx.unam.fi.eventos.inscripciones.negocio.InscripcionServicio;
import mx.unam.fi.eventos.seguridad.UsuarioPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CarteleraController {
    private final EventoServicio eventos;
    private final InscripcionServicio inscripciones;

    public CarteleraController(EventoServicio eventos, InscripcionServicio inscripciones) {
        this.eventos = eventos;
        this.inscripciones = inscripciones;
    }

    @GetMapping("/eventos")
    public String cartelera(@AuthenticationPrincipal UsuarioPrincipal principal,
                            @RequestParam(name = "id", required = false) Integer id,
                            @RequestParam(name = "q", required = false) String q,
                            @RequestParam(name = "categoria", required = false) Integer categoria,
                            @RequestParam(name = "proximos", required = false) String proximos,
                            Model modelo) {
        if (Mensajes.numero(id) > 0) {
            modelo.addAttribute("evento", eventos.consultar(id, principal.usuario()));
            modelo.addAttribute("inscripcion", inscripciones.de(id, principal.usuario()).orElse(null));
            return "evento";
        }
        modelo.addAttribute("q", q);
        modelo.addAttribute("categoriaElegida", Mensajes.numero(categoria));
        modelo.addAttribute("proximos", proximos != null);
        modelo.addAttribute("categorias", eventos.categorias());
        modelo.addAttribute("eventos",
                eventos.buscar(q, Mensajes.numero(categoria), proximos != null, true, 0));
        return "eventos";
    }
}
