package mx.unam.fi.eventos.usuarios.negocio;

import java.util.List;
import mx.unam.fi.eventos.administracion.negocio.AuditoriaServicio;
import mx.unam.fi.eventos.comun.ReglaNegocioException;
import mx.unam.fi.eventos.comun.Validar;
import mx.unam.fi.eventos.usuarios.persistencia.Rol;
import mx.unam.fi.eventos.usuarios.persistencia.Usuario;
import mx.unam.fi.eventos.usuarios.persistencia.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UsuarioServicio {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder codificador;
    private final AuditoriaServicio auditoria;

    public UsuarioServicio(UsuarioRepository usuarios, PasswordEncoder codificador, AuditoriaServicio auditoria) {
        this.usuarios = usuarios;
        this.codificador = codificador;
        this.auditoria = auditoria;
    }

    /** El autorregistro usa siempre PARTICIPANTE; solo un administrador elige otro rol. */
    public void crear(Rol rol, String nombre, String apellidos, String correo, String password) {
        String n = Validar.texto(nombre, "El nombre", 80);
        String a = Validar.texto(apellidos, "Los apellidos", 120);
        String c = Validar.correo(correo);
        String hash = codificador.encode(Validar.password(password));
        Validar.que(usuarios.findByCorreo(c).isEmpty(), "Ya existe una cuenta con ese correo.");
        Usuario nuevo = usuarios.save(new Usuario(rol, n, a, c, hash));
        auditoria.registrar(nuevo, "CREAR_CUENTA", "usuario", nuevo.getId());
    }

    public void cambiarPassword(int usuarioId, String actual, String nueva) {
        Validar.password(nueva);
        Usuario usuario = existente(usuarioId);
        Validar.que(actual != null && codificador.matches(actual, usuario.getPassword()),
                "La contraseña actual no es correcta.");
        usuario.cambiarPassword(codificador.encode(nueva));
        auditoria.registrar(usuario, "CAMBIAR_PASSWORD", "usuario", usuarioId);
    }

    public void administrar(Usuario administrador, int usuarioId, Rol rol, boolean activo) {
        Validar.que(administrador.isAdministrador(), "Solo un administrador puede modificar cuentas.");
        Validar.que(administrador.getId() != usuarioId, "No puede modificar su propio rol o estado.");
        existente(usuarioId).administrar(rol, activo);
        auditoria.registrar(administrador, "ADMINISTRAR_CUENTA", "usuario", usuarioId);
    }

    @Transactional(readOnly = true)
    public List<Usuario> todos() {
        return usuarios.findAllByOrderByApellidosAscNombreAsc();
    }

    private Usuario existente(int id) {
        return usuarios.findById(id).orElseThrow(() -> new ReglaNegocioException("El usuario no existe."));
    }
}
