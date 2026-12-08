package mx.unam.fi.eventos.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.unam.fi.eventos.administracion.PanelServicio;

import java.io.IOException;

@WebServlet("/admin/panel")
public class PanelServlet extends HttpServlet {
    private final PanelServicio servicio = new PanelServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("indicadores", servicio.indicadores());
        req.setAttribute("actividad", servicio.actividadReciente());
        Web.vista(req, resp, "panel");
    }
}
