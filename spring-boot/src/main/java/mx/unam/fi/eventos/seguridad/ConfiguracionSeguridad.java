package mx.unam.fi.eventos.seguridad;

import mx.unam.fi.eventos.usuarios.persistencia.UsuarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;

/**
 * G1: BCrypt. G4: reglas centralizadas y denegación por defecto.
 * G7: Spring Security cambia el identificador de sesión al autenticar.
 */
@Configuration
public class ConfiguracionSeguridad {
    /** Costo de BCrypt para contraseñas nuevas (2^12 iteraciones). */
    static final int COSTO_BCRYPT = 12;

    @Bean
    PasswordEncoder codificador() {
        return new BCryptPasswordEncoder(COSTO_BCRYPT);
    }

    @Bean
    UserDetailsService cuentas(UsuarioRepository usuarios) {
        return correo -> usuarios.findByCorreo(correo.trim().toLowerCase())
                .map(UsuarioPrincipal::new)
                .orElseThrow(() -> new UsernameNotFoundException("Cuenta no encontrada"));
    }

    @Bean
    SecurityFilterChain cadena(HttpSecurity http, UsuarioRepository usuarios) throws Exception {
        http.authorizeHttpRequests(reglas -> reglas
                        .requestMatchers("/login", "/registro", "/assets/**", "/error").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMINISTRADOR")
                        .requestMatchers("/gestion/**").hasAnyRole("ADMINISTRADOR", "ORGANIZADOR")
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("correo")
                        .passwordParameter("password")
                        .defaultSuccessUrl("/eventos", true)
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(salida -> salida.logoutSuccessUrl("/login?logout").permitAll())
                .sessionManagement(sesion -> sesion.sessionFixation(fijacion -> fijacion.changeSessionId()))
                .headers(encabezados -> encabezados.contentSecurityPolicy(politica -> politica
                        .policyDirectives("default-src 'self'; form-action 'self'; frame-ancestors 'none'")))
                .addFilterBefore(new FiltroCuentaVigente(usuarios), AuthorizationFilter.class);
        return http.build();
    }
}
