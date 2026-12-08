package mx.unam.fi.eventos.usuarios;

import mx.unam.fi.eventos.comun.BaseDatos;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class UsuarioDao {
    private static final String SELECCION =
            "SELECT u.id, u.nombre, u.apellidos, u.correo, r.nombre AS rol, u.activo FROM usuario u JOIN rol r ON r.id = u.rol_id";

    private static Usuario mapear(ResultSet rs) throws SQLException {
        return new Usuario(rs.getInt("id"), rs.getString("nombre"), rs.getString("apellidos"),
                rs.getString("correo"), Rol.valueOf(rs.getString("rol")), rs.getBoolean("activo"));
    }

    public Optional<Usuario> porId(Connection con, int id) throws SQLException {
        return BaseDatos.uno(con, SELECCION + " WHERE u.id = ?", UsuarioDao::mapear, id);
    }

    public Optional<Usuario> porCorreo(Connection con, String correo) throws SQLException {
        return BaseDatos.uno(con, SELECCION + " WHERE u.correo = ?", UsuarioDao::mapear, correo);
    }

    public List<Usuario> todos(Connection con) throws SQLException {
        return BaseDatos.lista(con, SELECCION + " ORDER BY u.apellidos, u.nombre", UsuarioDao::mapear);
    }

    public String password(Connection con, int id) throws SQLException {
        return BaseDatos.uno(con, "SELECT password FROM usuario WHERE id = ?", rs -> rs.getString(1), id).orElse("");
    }

    public int crear(Connection con, Rol rol, String nombre, String apellidos, String correo, String password)
            throws SQLException {
        return BaseDatos.insertar(con,
                "INSERT INTO usuario (rol_id, nombre, apellidos, correo, password) VALUES (?,?,?,?,?)",
                rol.getId(), nombre, apellidos, correo, password);
    }

    public void cambiarPassword(Connection con, int id, String password) throws SQLException {
        BaseDatos.actualizar(con, "UPDATE usuario SET password = ? WHERE id = ?", password, id);
    }

    public void administrar(Connection con, int id, Rol rol, boolean activo) throws SQLException {
        BaseDatos.actualizar(con, "UPDATE usuario SET rol_id = ?, activo = ? WHERE id = ?", rol.getId(), activo, id);
    }
}
