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
public class CuentaController {
    private final UsuarioServicio servicio;

    public CuentaController(UsuarioServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/")
    public String inicio() {
        return "redirect:/eventos";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/registro")
    public String registro() {
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(@RequestParam("nombre") String nombre, @RequestParam("apellidos") String apellidos,
                            @RequestParam("correo") String correo, @RequestParam("password") String password,
                            Model modelo, RedirectAttributes atributos) {
        try {
            servicio.crear(Rol.PARTICIPANTE, nombre, apellidos, correo, password);
        } catch (ReglaNegocioException e) {
            modelo.addAttribute("error", e.getMessage());
            return "registro";
        }
        Mensajes.poner(atributos, "ok", "Cuenta creada. Ya puede iniciar sesión.");
        return "redirect:/login";
    }

    @GetMapping("/perfil")
    public String perfil() {
        return "perfil";
    }

    @PostMapping("/perfil")
    public String cambiar(@AuthenticationPrincipal UsuarioPrincipal principal, @RequestParam("actual") String actual,
                          @RequestParam("nueva") String nueva, RedirectAttributes atributos) {
        return Mensajes.operar(atributos, "/perfil", "Contraseña actualizada.",
                () -> servicio.cambiarPassword(principal.usuario().getId(), actual, nueva));
    }
}
