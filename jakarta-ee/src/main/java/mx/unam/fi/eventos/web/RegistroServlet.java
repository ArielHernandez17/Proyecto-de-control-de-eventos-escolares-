package mx.unam.fi.eventos.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.unam.fi.eventos.comun.ReglaNegocioException;
import mx.unam.fi.eventos.usuarios.Rol;
import mx.unam.fi.eventos.usuarios.UsuarioServicio;

import java.io.IOException;

@WebServlet("/registro")
public class RegistroServlet extends HttpServlet {
    private final UsuarioServicio servicio = new UsuarioServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Web.vista(req, resp, "registro");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            servicio.crear(Rol.PARTICIPANTE, req.getParameter("nombre"), req.getParameter("apellidos"),
                    req.getParameter("correo"), req.getParameter("password"));
            Web.mensaje(req, "ok", "Cuenta creada. Ya puede iniciar sesión.");
            Web.redirigir(req, resp, "/login");
        } catch (ReglaNegocioException e) {
            req.setAttribute("error", e.getMessage());
            Web.vista(req, resp, "registro");
        }
    }
}
