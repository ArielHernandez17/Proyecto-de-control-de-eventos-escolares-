package mx.unam.fi.eventos.seguridad;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/** Exige en cada POST el token guardado en la sesión y añade encabezados de seguridad. */
@WebFilter("/*")
public class FiltroCsrf extends HttpFilter {
    private static final SecureRandom ALEATORIO = new SecureRandom();

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain cadena)
            throws IOException, ServletException {
        req.setCharacterEncoding("UTF-8");
        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.setHeader("X-Frame-Options", "DENY");
        resp.setHeader("Content-Security-Policy", "default-src 'self'; form-action 'self'; frame-ancestors 'none'");
        if (req.getRequestURI().startsWith(req.getContextPath() + "/assets/")) {
            cadena.doFilter(req, resp);
            return;
        }
        resp.setHeader("Cache-Control", "no-store");
        HttpSession sesion = req.getSession();
        String token = (String) sesion.getAttribute("csrf");
        if (token == null) {
            byte[] bytes = new byte[32];
            ALEATORIO.nextBytes(bytes);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            sesion.setAttribute("csrf", token);
        }
        if ("POST".equals(req.getMethod())) {
            String recibido = req.getParameter("_csrf");
            if (recibido == null || !MessageDigest.isEqual(token.getBytes(StandardCharsets.UTF_8),
                    recibido.getBytes(StandardCharsets.UTF_8))) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
        }
        cadena.doFilter(req, resp);
    }
}
