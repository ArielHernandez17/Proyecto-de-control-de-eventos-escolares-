package mx.unam.fi.eventos.seguridad;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import mx.unam.fi.eventos.usuarios.persistencia.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/** Cierra la sesión si la cuenta fue desactivada o cambió de rol. */
public class FiltroCuentaVigente extends OncePerRequestFilter {
    private final UsuarioRepository usuarios;

    public FiltroCuentaVigente(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain cadena)
            throws ServletException, IOException {
        Authentication actual = SecurityContextHolder.getContext().getAuthentication();
        if (actual != null && actual.getPrincipal() instanceof UsuarioPrincipal principal) {
            boolean vigente = usuarios.findById(principal.usuario().getId())
                    .filter(u -> u.isActivo() && u.getRol() == principal.usuario().getRol())
                    .isPresent();
            if (!vigente) {
                SecurityContextHolder.clearContext();
                HttpSession sesion = request.getSession(false);
                if (sesion != null) {
                    sesion.invalidate();
                }
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }
        }
        cadena.doFilter(request, response);
    }
}
