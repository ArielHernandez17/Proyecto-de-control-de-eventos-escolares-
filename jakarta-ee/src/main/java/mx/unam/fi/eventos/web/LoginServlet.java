package mx.unam.fi.eventos.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.unam.fi.eventos.usuarios.Usuario;
import mx.unam.fi.eventos.usuarios.UsuarioServicio;

import java.io.IOException;
import java.util.Optional;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final UsuarioServicio servicio = new UsuarioServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Web.vista(req, resp, "login");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Optional<Usuario> usuario = servicio.autenticar(req.getParameter("correo"), req.getParameter("password"));
        if (usuario.isEmpty()) {
            req.setAttribute("error", "Correo o contraseña incorrectos.");
            Web.vista(req, resp, "login");
            return;
        }
        // Corrección de G7: se rota el identificador para impedir la fijación de sesión.
        req.getSession();
        req.changeSessionId();
        req.getSession().setAttribute("usuario", usuario.get());
        Web.redirigir(req, resp, "/eventos");
    }
}
