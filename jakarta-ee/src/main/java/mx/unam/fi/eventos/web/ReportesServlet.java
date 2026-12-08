package mx.unam.fi.eventos.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mx.unam.fi.eventos.usuarios.Usuario;
import mx.unam.fi.eventos.eventos.EventoServicio;
import mx.unam.fi.eventos.eventos.FiltroEventos;
import mx.unam.fi.eventos.reportes.Csv;
import mx.unam.fi.eventos.reportes.Reporte;
import mx.unam.fi.eventos.reportes.ReporteServicio;

import java.io.IOException;
import java.util.Set;

@WebServlet("/gestion/reportes")
public class ReportesServlet extends HttpServlet {
    private static final Set<String> TIPOS = Set.of("eventos", "participantes", "inscripciones", "asistencia");
    private final ReporteServicio reportes = new ReporteServicio();
    private final EventoServicio eventos = new EventoServicio();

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
        String pedido = req.getParameter("tipo");
        String tipo = pedido != null && TIPOS.contains(pedido) ? pedido : "eventos";
        Reporte reporte = reportes.generar(tipo, Web.entero(req, "evento"), usuario);
        if ("csv".equals(req.getParameter("formato"))) {
            resp.setContentType("text/csv; charset=UTF-8");
            resp.setHeader("Content-Disposition", "attachment; filename=reporte-" + tipo + ".csv");
            resp.getWriter().write(Csv.generar(reporte.getEncabezados(), reporte.getFilas()));
            return;
        }
        req.setAttribute("tipo", tipo);
        req.setAttribute("reporte", reporte);
        req.setAttribute("eventos", eventos.buscar(new FiltroEventos(null, 0, false, false,
                usuario.isAdministrador() ? 0 : usuario.getId())));
        Web.vista(req, resp, "reportes");
    }
}
