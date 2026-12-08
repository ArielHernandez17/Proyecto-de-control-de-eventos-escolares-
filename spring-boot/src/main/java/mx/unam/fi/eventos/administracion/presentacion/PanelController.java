package mx.unam.fi.eventos.administracion.presentacion;

import mx.unam.fi.eventos.administracion.negocio.PanelServicio;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PanelController {
    private final PanelServicio servicio;

    public PanelController(PanelServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/admin/panel")
    public String panel(Model modelo) {
        modelo.addAttribute("indicadores", servicio.indicadores());
        modelo.addAttribute("actividad", servicio.actividadReciente());
        return "panel";
    }
}
