package mx.unam.fi.eventos.usuarios.presentacion;

import mx.unam.fi.eventos.comun.Mensajes;
import mx.unam.fi.eventos.comun.ReglaNegocioException;
import mx.unam.fi.eventos.seguridad.UsuarioPrincipal;
import mx.unam.fi.eventos.usuarios.negocio.UsuarioServicio;
import mx.unam.fi.eventos.usuarios.persistencia.Rol;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UsuariosController {
    private final UsuarioServicio servicio;

    public UsuariosController(UsuarioServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/admin/usuarios")
    public String listar(Model modelo) {
        modelo.addAttribute("usuarios", servicio.todos());
        modelo.addAttribute("roles", Rol.values());
        return "usuarios";
    }

    @PostMapping("/admin/usuarios")
    public String guardar(@AuthenticationPrincipal UsuarioPrincipal principal,
                          @RequestParam(name = "accion", required = false) String accion,
                          @RequestParam(name = "id", required = false) Integer id,
                          @RequestParam("rol") String rol,
                          @RequestParam(name = "activo", required = false) String activo,
                          @RequestParam(name = "nombre", required = false) String nombre,
                          @RequestParam(name = "apellidos", required = false) String apellidos,
                          @RequestParam(name = "correo", required = false) String correo,
                          @RequestParam(name = "password", required = false) String password,
                          RedirectAttributes atributos) {
        if ("crear".equals(accion)) {
            return Mensajes.operar(atributos, "/admin/usuarios", "Cuenta creada.",
                    () -> servicio.crear(rolDe(rol), nombre, apellidos, correo, password));
        }
        return Mensajes.operar(atributos, "/admin/usuarios", "Cuenta actualizada.",
                () -> servicio.administrar(principal.usuario(), Mensajes.numero(id), rolDe(rol), activo != null));
    }

    private static Rol rolDe(String nombre) {
        for (Rol rol : Rol.values()) {
            if (rol.name().equals(nombre)) {
                return rol;
            }
        }
        throw new ReglaNegocioException("Rol no válido.");
    }
}
