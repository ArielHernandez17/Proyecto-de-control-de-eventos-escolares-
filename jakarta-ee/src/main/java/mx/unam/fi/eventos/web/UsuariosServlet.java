package mx.unam.fi.eventos.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mx.unam.fi.eventos.usuarios.Usuario;
import mx.unam.fi.eventos.comun.ReglaNegocioException;
import mx.unam.fi.eventos.usuarios.Rol;
import mx.unam.fi.eventos.usuarios.UsuarioServicio;

import java.io.IOException;

@WebServlet("/admin/usuarios")
public class UsuariosServlet extends HttpServlet {
    private final UsuarioServicio servicio = new UsuarioServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // G4 (línea base): comprobación de sesión copiada en cada Servlet.
        HttpSession sesion = req.getSession(false);
        Usuario usuario = sesion == null ? null : (Usuario) sesion.getAttribute("usuario");
        if (usuario == null) {
            Web.redirigir(req, resp, "/login");
            return;
        }
        if (!usuario.isAdministrador()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        req.setAttribute("usuarios", servicio.todos());
        req.setAttribute("roles", Rol.values());
        Web.vista(req, resp, "usuarios");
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
        if (!usuario.isAdministrador()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        if ("crear".equals(req.getParameter("accion"))) {
            Web.operar(req, resp, "/admin/usuarios", "Cuenta creada.", () -> servicio.crear(rol(req),
                    req.getParameter("nombre"), req.getParameter("apellidos"), req.getParameter("correo"),
                    req.getParameter("password")));
        } else {
            Web.operar(req, resp, "/admin/usuarios", "Cuenta actualizada.", () -> servicio.administrar(
                    usuario, Web.entero(req, "id"), rol(req), req.getParameter("activo") != null));
        }
    }

    private static Rol rol(HttpServletRequest req) {
        for (Rol rol : Rol.values()) {
            if (rol.name().equals(req.getParameter("rol"))) {
                return rol;
            }
        }
        throw new ReglaNegocioException("Rol no válido.");
    }
}
