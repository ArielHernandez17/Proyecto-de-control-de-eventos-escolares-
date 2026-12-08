package mx.unam.fi.eventos.comun;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Patrón POST-redirect-GET: ejecuta, guarda el resultado como mensaje y redirige. */
public final class Mensajes {
    private Mensajes() {
    }

    public static String operar(RedirectAttributes atributos, String destino, String exito, Runnable accion) {
        try {
            accion.run();
            poner(atributos, "ok", exito);
        } catch (ReglaNegocioException e) {
            poner(atributos, "error", e.getMessage());
        }
        return "redirect:" + destino;
    }

    public static void poner(RedirectAttributes atributos, String tipo, String texto) {
        atributos.addFlashAttribute("mensajeTipo", tipo);
        atributos.addFlashAttribute("mensaje", texto);
    }

    public static int numero(Integer valor) {
        return valor == null ? 0 : valor;
    }
}
