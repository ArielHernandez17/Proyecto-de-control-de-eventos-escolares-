package mx.unam.fi.eventos.eventos.presentacion;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import mx.unam.fi.eventos.comun.Mensajes;
import mx.unam.fi.eventos.comun.ReglaNegocioException;
import mx.unam.fi.eventos.eventos.negocio.DatosEvento;
import mx.unam.fi.eventos.eventos.negocio.EventoServicio;
import mx.unam.fi.eventos.eventos.persistencia.Evento;
import mx.unam.fi.eventos.seguridad.UsuarioPrincipal;
import mx.unam.fi.eventos.usuarios.persistencia.Usuario;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class GestionEventosController {
    private static final String LISTA = "/gestion/eventos";
    private final EventoServicio servicio;

    public GestionEventosController(EventoServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/gestion/eventos")
    public String consultar(@AuthenticationPrincipal UsuarioPrincipal principal,
                            @RequestParam(name = "nuevo", required = false) String nuevo,
                            @RequestParam(name = "editar", required = false) Integer editar,
                            @RequestParam(name = "q", required = false) String q, Model modelo) {
        Usuario usuario = principal.usuario();
        if (nuevo != null) {
            return formulario(modelo, DatosEvento.vacio());
        }
        if (editar != null) {
            Evento e = servicio.paraAdministrar(editar, usuario);
            return formulario(modelo, new DatosEvento(e.getId(), e.getTitulo(), e.getDescripcion(),
                    e.getUbicacion(), e.getCategoria().getId(), e.getCupoMaximo(), e.getInicio(), e.getFin()));
        }
        modelo.addAttribute("q", q);
        modelo.addAttribute("eventos",
                servicio.buscar(q, 0, false, false, usuario.isAdministrador() ? 0 : usuario.getId()));
        return "gestion-eventos";
    }

    @PostMapping(value = "/gestion/eventos", params = "accion=guardar")
    public String guardar(@AuthenticationPrincipal UsuarioPrincipal principal, @RequestParam("id") int id,
                          @RequestParam("titulo") String titulo, @RequestParam("descripcion") String descripcion,
                          @RequestParam("ubicacion") String ubicacion,
                          @RequestParam(name = "categoria", required = false) Integer categoria,
                          @RequestParam(name = "cupo", required = false) Integer cupo,
                          @RequestParam("inicio") String inicio, @RequestParam("fin") String fin,
                          Model modelo, RedirectAttributes atributos) {
        DatosEvento datos = new DatosEvento(id, titulo, descripcion, ubicacion, Mensajes.numero(categoria),
                Mensajes.numero(cupo), null, null);
        try {
            datos = new DatosEvento(id, titulo, descripcion, ubicacion, datos.categoriaId(), datos.cupo(),
                    fecha(inicio), fecha(fin));
            servicio.guardar(datos, principal.usuario());
        } catch (ReglaNegocioException e) {
            modelo.addAttribute("error", e.getMessage());
            return formulario(modelo, datos);
        }
        Mensajes.poner(atributos, "ok", "Evento guardado.");
        return "redirect:" + LISTA;
    }

    @PostMapping(value = "/gestion/eventos", params = "accion=publicar")
    public String publicar(@AuthenticationPrincipal UsuarioPrincipal principal, @RequestParam("id") int id,
                           RedirectAttributes atributos) {
        return Mensajes.operar(atributos, LISTA, "Evento publicado.",
                () -> servicio.publicar(id, principal.usuario(), true));
    }

    @PostMapping(value = "/gestion/eventos", params = "accion=despublicar")
    public String despublicar(@AuthenticationPrincipal UsuarioPrincipal principal, @RequestParam("id") int id,
                              RedirectAttributes atributos) {
        return Mensajes.operar(atributos, LISTA, "Evento retirado de la cartelera.",
                () -> servicio.publicar(id, principal.usuario(), false));
    }

    @PostMapping(value = "/gestion/eventos", params = "accion=cancelar")
    public String cancelar(@AuthenticationPrincipal UsuarioPrincipal principal, @RequestParam("id") int id,
                           RedirectAttributes atributos) {
        return Mensajes.operar(atributos, LISTA, "Evento cancelado.",
                () -> servicio.cancelar(id, principal.usuario()));
    }

    @PostMapping(value = "/gestion/eventos", params = "accion=eliminar")
    public String eliminar(@AuthenticationPrincipal UsuarioPrincipal principal, @RequestParam("id") int id,
                           RedirectAttributes atributos) {
        return Mensajes.operar(atributos, LISTA, "Evento eliminado.",
                () -> servicio.eliminar(id, principal.usuario()));
    }

    private static LocalDateTime fecha(String valor) {
        try {
            return valor == null || valor.isBlank() ? null : LocalDateTime.parse(valor);
        } catch (DateTimeParseException e) {
            throw new ReglaNegocioException("La fecha no tiene un formato válido.");
        }
    }

    private String formulario(Model modelo, DatosEvento datos) {
        modelo.addAttribute("datos", datos);
        modelo.addAttribute("categorias", servicio.categorias());
        return "evento-formulario";
    }
}
