package mx.unam.fi.eventos.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mx.unam.fi.eventos.usuarios.Usuario;
import mx.unam.fi.eventos.asistencia.AsistenciaServicio;
import mx.unam.fi.eventos.comun.ReglaNegocioException;
import mx.unam.fi.eventos.eventos.EventoServicio;
import mx.unam.fi.eventos.inscripciones.InscripcionServicio;

import java.io.IOException;

@WebServlet("/gestion/participantes")
public class ParticipantesServlet extends HttpServlet {
    private final EventoServicio eventos = new EventoServicio();
    private final InscripcionServicio inscripciones = new InscripcionServicio();
    private final AsistenciaServicio asistencia = new AsistenciaServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // G4 (línea base): comprobación de sesión copiada en cada Servlet.
        HttpSession sesion = req.getSession(false);
        Usuario usuario = sesion == null ? null : (Usuario) sesion.getAttribute("usuario");
        if (usuario == null) {
            Web.redirigir(req, resp, "/login");
            return;
        }
        if (!usuario.isGestor()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        try {
            int id = Web.entero(req, "evento");
            req.setAttribute("evento", eventos.paraAdministrar(id, usuario));
            req.setAttribute("inscripciones", inscripciones.delEvento(id, usuario));
            Web.vista(req, resp, "participantes");
        } catch (ReglaNegocioException e) {
            Web.mensaje(req, "error", e.getMessage());
            Web.redirigir(req, resp, "/gestion/eventos");
        }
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
        if (!usuario.isGestor()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String destino = "/gestion/participantes?evento=" + Web.entero(req, "evento");
        if ("cancelar".equals(req.getParameter("accion"))) {
            Web.operar(req, resp, destino, "Inscripción cancelada.",
                    () -> inscripciones.cancelar(Web.entero(req, "id"), usuario));
        } else {
            Web.operar(req, resp, destino, "Asistencia registrada.",
                    () -> asistencia.registrar(Web.entero(req, "id"), usuario));
        }
    }
}
