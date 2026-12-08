package mx.unam.fi.eventos.usuarios;

import mx.unam.fi.eventos.comun.Auditoria;
import mx.unam.fi.eventos.comun.BaseDatos;
import mx.unam.fi.eventos.comun.ReglaNegocioException;
import mx.unam.fi.eventos.comun.Validar;

import java.util.List;
import java.util.Optional;

public class UsuarioServicio {
    private final UsuarioDao dao = new UsuarioDao();

    public Optional<Usuario> autenticar(String correo, String password) {
        if (correo == null || password == null) {
            return Optional.empty();
        }
        return BaseDatos.leer(con -> {
            Optional<Usuario> usuario = dao.porCorreo(con, correo.trim().toLowerCase());
            if (usuario.isEmpty() || !usuario.get().isActivo()
                    || !Contrasenas.coincide(password, dao.password(con, usuario.get().getId()))) {
                return Optional.<Usuario>empty();
            }
            return usuario;
        });
    }

    /** El autorregistro usa siempre PARTICIPANTE; solo un administrador elige otro rol. */
    public int crear(Rol rol, String nombre, String apellidos, String correo, String password) {
        String n = Validar.texto(nombre, "El nombre", 80);
        String a = Validar.texto(apellidos, "Los apellidos", 120);
        String c = Validar.correo(correo);
        String p = Contrasenas.proteger(Validar.password(password));
        return BaseDatos.transaccion(con -> {
            Validar.que(dao.porCorreo(con, c).isEmpty(), "Ya existe una cuenta con ese correo.");
            int id = dao.crear(con, rol, n, a, c, p);
            Auditoria.registrar(con, id, "CREAR_CUENTA", "usuario", id);
            return id;
        });
    }

    public void cambiarPassword(int usuarioId, String actual, String nueva) {
        Validar.password(nueva);
        BaseDatos.transaccion(con -> {
            Validar.que(Contrasenas.coincide(actual, dao.password(con, usuarioId)),
                    "La contraseña actual no es correcta.");
            dao.cambiarPassword(con, usuarioId, Contrasenas.proteger(nueva));
            Auditoria.registrar(con, usuarioId, "CAMBIAR_PASSWORD", "usuario", usuarioId);
            return null;
        });
    }

    public void administrar(Usuario administrador, int usuarioId, Rol rol, boolean activo) {
        Validar.que(administrador.isAdministrador(), "Solo un administrador puede modificar cuentas.");
        Validar.que(administrador.getId() != usuarioId, "No puede modificar su propio rol o estado.");
        BaseDatos.transaccion(con -> {
            dao.porId(con, usuarioId).orElseThrow(() -> new ReglaNegocioException("El usuario no existe."));
            dao.administrar(con, usuarioId, rol, activo);
            Auditoria.registrar(con, administrador.getId(), "ADMINISTRAR_CUENTA", "usuario", usuarioId);
            return null;
        });
    }

    public List<Usuario> todos() {
        return BaseDatos.leer(dao::todos);
    }

    public Optional<Usuario> porId(int id) {
        return BaseDatos.leer(con -> dao.porId(con, id));
    }
}
