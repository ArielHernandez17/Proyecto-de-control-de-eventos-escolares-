package mx.unam.fi.eventos.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mx.unam.fi.eventos.usuarios.Usuario;
import mx.unam.fi.eventos.comun.ReglaNegocioException;
import mx.unam.fi.eventos.eventos.EventoServicio;
import mx.unam.fi.eventos.eventos.FiltroEventos;
import mx.unam.fi.eventos.inscripciones.InscripcionServicio;

import java.io.IOException;

@WebServlet("/eventos")
public class EventosServlet extends HttpServlet {
    private final EventoServicio eventos = new EventoServicio();
    private final InscripcionServicio inscripciones = new InscripcionServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // G4 (línea base): comprobación de sesión copiada en cada Servlet.
        HttpSession sesion = req.getSession(false);
        Usuario usuario = sesion == null ? null : (Usuario) sesion.getAttribute("usuario");
        if (usuario == null) {
            Web.redirigir(req, resp, "/login");
            return;
        }
        try {
            int id = Web.entero(req, "id");
            if (id > 0) {
                req.setAttribute("evento", eventos.consultar(id, usuario));
                req.setAttribute("inscripcion", inscripciones.de(id, usuario).orElse(null));
                Web.vista(req, resp, "evento");
                return;
            }
            req.setAttribute("categorias", eventos.categorias());
            req.setAttribute("eventos", eventos.buscar(new FiltroEventos(req.getParameter("q"),
                    Web.entero(req, "categoria"), req.getParameter("proximos") != null, true, 0)));
            Web.vista(req, resp, "eventos");
        } catch (ReglaNegocioException e) {
            Web.mensaje(req, "error", e.getMessage());
            Web.redirigir(req, resp, "/eventos");
        }
    }
}
