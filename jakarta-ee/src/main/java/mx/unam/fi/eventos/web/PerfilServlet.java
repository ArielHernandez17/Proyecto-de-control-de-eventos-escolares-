package mx.unam.fi.eventos.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mx.unam.fi.eventos.usuarios.Usuario;
import mx.unam.fi.eventos.usuarios.UsuarioServicio;

import java.io.IOException;

@WebServlet("/perfil")
public class PerfilServlet extends HttpServlet {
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
        Web.vista(req, resp, "perfil");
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
        Web.operar(req, resp, "/perfil", "Contraseña actualizada.", () -> servicio.cambiarPassword(
                usuario.getId(), req.getParameter("actual"), req.getParameter("nueva")));
    }
}
