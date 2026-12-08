package mx.unam.fi.eventos.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.unam.fi.eventos.comun.ReglaNegocioException;
import mx.unam.fi.eventos.usuarios.Usuario;

import java.io.IOException;

/** Utilidades comunes de los controladores. */
public final class Web {
    @FunctionalInterface
    public interface Accion {
        void ejecutar();
    }

    private Web() {
    }

    /** Usuario ya validado por FiltroAutenticacion. */
    public static Usuario usuario(HttpServletRequest req) {
        return (Usuario) req.getSession().getAttribute("usuario");
    }

    public static int entero(HttpServletRequest req, String nombre) {
        String valor = req.getParameter(nombre);
        if (valor == null || valor.isBlank()) {
            return 0;
        }
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            throw new ReglaNegocioException("El valor de " + nombre + " no es un número válido.");
        }
    }

    public static void vista(HttpServletRequest req, HttpServletResponse resp, String nombre)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/jsp/" + nombre + ".jsp").forward(req, resp);
    }

    public static void redirigir(HttpServletRequest req, HttpServletResponse resp, String ruta) throws IOException {
        resp.sendRedirect(req.getContextPath() + ruta);
    }

    public static void mensaje(HttpServletRequest req, String tipo, String texto) {
        req.getSession().setAttribute("mensajeTipo", tipo);
        req.getSession().setAttribute("mensaje", texto);
    }

    /** Ejecuta una operación, guarda el resultado como mensaje y redirige (patrón POST-redirect-GET). */
    public static void operar(HttpServletRequest req, HttpServletResponse resp, String destino, String exito,
                              Accion accion) throws IOException {
        try {
            accion.ejecutar();
            mensaje(req, "ok", exito);
        } catch (ReglaNegocioException e) {
            mensaje(req, "error", e.getMessage());
        }
        redirigir(req, resp, destino);
    }
}
