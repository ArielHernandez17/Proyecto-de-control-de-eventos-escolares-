package mx.unam.fi.eventos.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mx.unam.fi.eventos.usuarios.Usuario;
import mx.unam.fi.eventos.inscripciones.InscripcionServicio;

import java.io.IOException;

@WebServlet("/inscripciones")
public class InscripcionesServlet extends HttpServlet {
    private final InscripcionServicio servicio = new InscripcionServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // G4 (línea base): comprobación de sesión copiada en cada Servlet.
        HttpSession sesion = req.getSession(false);
        Usuario usuario = sesion == null ? null : (Usuario) sesion.getAttribute("usuario");
        if (usuario == null) {
            Web.redirigir(req, resp, "/login");
            return;
        }
        req.setAttribute("inscripciones", servicio.historial(usuario));
        Web.vista(req, resp, "inscripciones");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // G4 (línea base): comprobación de sesión copiada en cada Servlet.
        HttpSession sesion = req.getSession(false);
        Usuario usuario = sesion == null ? null : (Usuario) sesion.getAttribute("usuario");
        if (usuario == null) {
            Web.redirigir(req, resp, "/login");
            return;
        }
        if ("cancelar".equals(req.getParameter("accion"))) {
            Web.operar(req, resp, "/inscripciones", "Inscripción cancelada.",
                    () -> servicio.cancelar(Web.entero(req, "id"), usuario));
        } else {
            Web.operar(req, resp, "/inscripciones", "Inscripción confirmada.",
                    () -> servicio.inscribir(Web.entero(req, "evento"), usuario));
        }
    }
}
