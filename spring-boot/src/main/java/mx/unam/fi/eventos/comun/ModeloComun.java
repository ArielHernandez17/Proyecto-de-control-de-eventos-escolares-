package mx.unam.fi.eventos.comun;

import mx.unam.fi.eventos.seguridad.UsuarioPrincipal;
import mx.unam.fi.eventos.usuarios.persistencia.Usuario;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Datos comunes a las vistas y manejo central de errores esperados. */
@ControllerAdvice
public class ModeloComun {

    @ModelAttribute("u")
    public Usuario usuario(@AuthenticationPrincipal UsuarioPrincipal principal) {
        return principal == null ? null : principal.usuario();
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public String regla(ReglaNegocioException e, RedirectAttributes atributos) {
        Mensajes.poner(atributos, "error", e.getMessage());
        return "redirect:/eventos";
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public String parametro(RedirectAttributes atributos) {
        Mensajes.poner(atributos, "error", "Un parámetro no tiene un formato válido.");
        return "redirect:/eventos";
    }
}
