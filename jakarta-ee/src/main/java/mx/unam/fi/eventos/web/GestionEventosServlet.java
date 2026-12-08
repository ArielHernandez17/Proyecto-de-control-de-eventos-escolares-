package mx.unam.fi.eventos.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mx.unam.fi.eventos.usuarios.Usuario;
import mx.unam.fi.eventos.comun.ReglaNegocioException;
import mx.unam.fi.eventos.eventos.Evento;
import mx.unam.fi.eventos.eventos.EventoServicio;
import mx.unam.fi.eventos.eventos.FiltroEventos;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

@WebServlet("/gestion/eventos")
public class GestionEventosServlet extends HttpServlet {
    private final EventoServicio servicio = new EventoServicio();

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
            if (req.getParameter("nuevo") != null) {
                formulario(req, resp, new Evento());
            } else if (req.getParameter("editar") != null) {
                formulario(req, resp, servicio.paraAdministrar(Web.entero(req, "editar"), usuario));
            } else {
                int organizador = usuario.isAdministrador() ? 0 : usuario.getId();
                req.setAttribute("eventos", servicio.buscar(
                        new FiltroEventos(req.getParameter("q"), 0, false, false, organizador)));
                Web.vista(req, resp, "gestion-eventos");
            }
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
        String accion = String.valueOf(req.getParameter("accion"));
        String destino = "/gestion/eventos";
        switch (accion) {
            case "guardar" -> guardar(req, resp, usuario);
            case "publicar" -> Web.operar(req, resp, destino, "Evento publicado.",
                    () -> servicio.publicar(Web.entero(req, "id"), usuario, true));
            case "despublicar" -> Web.operar(req, resp, destino, "Evento retirado de la cartelera.",
                    () -> servicio.publicar(Web.entero(req, "id"), usuario, false));
            case "cancelar" -> Web.operar(req, resp, destino, "Evento cancelado.",
                    () -> servicio.cancelar(Web.entero(req, "id"), usuario));
            case "eliminar" -> Web.operar(req, resp, destino, "Evento eliminado.",
                    () -> servicio.eliminar(Web.entero(req, "id"), usuario));
            default -> resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    private void guardar(HttpServletRequest req, HttpServletResponse resp, Usuario usuario)
            throws ServletException, IOException {
        Evento evento = new Evento();
        try {
            evento.setId(Web.entero(req, "id"));
            evento.setTitulo(req.getParameter("titulo"));
            evento.setDescripcion(req.getParameter("descripcion"));
            evento.setUbicacion(req.getParameter("ubicacion"));
            evento.setCategoriaId(Web.entero(req, "categoria"));
            evento.setCupoMaximo(Web.entero(req, "cupo"));
            evento.setInicio(fecha(req.getParameter("inicio")));
            evento.setFin(fecha(req.getParameter("fin")));
            servicio.guardar(evento, usuario);
            Web.mensaje(req, "ok", "Evento guardado.");
            Web.redirigir(req, resp, "/gestion/eventos");
        } catch (ReglaNegocioException e) {
            req.setAttribute("error", e.getMessage());
            formulario(req, resp, evento);
        }
    }

    private static LocalDateTime fecha(String valor) {
        try {
            return valor == null || valor.isBlank() ? null : LocalDateTime.parse(valor);
        } catch (DateTimeParseException e) {
            throw new ReglaNegocioException("La fecha no tiene un formato válido.");
        }
    }

    private void formulario(HttpServletRequest req, HttpServletResponse resp, Evento evento)
            throws ServletException, IOException {
        req.setAttribute("evento", evento);
        req.setAttribute("categorias", servicio.categorias());
        Web.vista(req, resp, "evento-formulario");
    }
}
