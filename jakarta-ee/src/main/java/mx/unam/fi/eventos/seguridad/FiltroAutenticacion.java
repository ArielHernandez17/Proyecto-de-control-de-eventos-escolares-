package mx.unam.fi.eventos.seguridad;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mx.unam.fi.eventos.usuarios.Usuario;
import mx.unam.fi.eventos.usuarios.UsuarioServicio;

import java.io.IOException;
import java.util.Optional;
import java.util.Set;

/**
 * Corrección de G4: punto único de autenticación y autorización por rol.
 * Todo lo que no esté en la lista pública exige sesión (denegar por defecto).
 */
public class FiltroAutenticacion extends HttpFilter {
    private static final Set<String> PUBLICAS = Set.of("/login", "/registro", "/logout");
    private final transient UsuarioServicio usuarios = new UsuarioServicio();

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain cadena)
            throws IOException, ServletException {
        // servletPath ya viene decodificado y normalizado por el contenedor.
        String ruta = req.getServletPath() + (req.getPathInfo() == null ? "" : req.getPathInfo());
        if (PUBLICAS.contains(ruta) || ruta.startsWith("/assets/")) {
            cadena.doFilter(req, resp);
            return;
        }
        Optional<Usuario> vigente = vigente(req.getSession(false));
        if (vigente.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        if (!permitido(ruta, vigente.get())) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        cadena.doFilter(req, resp);
    }

    /** Relee la cuenta para que una baja o un cambio de rol surtan efecto de inmediato. */
    private Optional<Usuario> vigente(HttpSession sesion) {
        if (sesion == null || !(sesion.getAttribute("usuario") instanceof Usuario guardado)) {
            return Optional.empty();
        }
        Optional<Usuario> actual = usuarios.porId(guardado.getId()).filter(Usuario::isActivo);
        if (actual.isEmpty()) {
            sesion.invalidate();
        } else {
            sesion.setAttribute("usuario", actual.get());
        }
        return actual;
    }

    static boolean permitido(String ruta, Usuario usuario) {
        if (ruta.startsWith("/admin/")) {
            return usuario.isAdministrador();
        }
        if (ruta.startsWith("/gestion/")) {
            return usuario.isGestor();
        }
        return true;
    }
}
