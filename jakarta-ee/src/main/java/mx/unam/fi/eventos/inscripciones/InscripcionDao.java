package mx.unam.fi.eventos.inscripciones;

import mx.unam.fi.eventos.comun.BaseDatos;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InscripcionDao {
    private static final String SELECCION = """
            SELECT i.id, i.evento_id, i.usuario_id, e.titulo, CONCAT(u.nombre, ' ', u.apellidos) AS participante,
              u.correo, i.estado, DATE_FORMAT(i.inscrito_en, '%d/%m/%Y %H:%i') AS fecha,
              DATE_FORMAT(e.inicio, '%d/%m/%Y %H:%i') AS inicio_evento, a.id IS NOT NULL AS asistio
            FROM inscripcion i
            JOIN evento e ON e.id = i.evento_id
            JOIN usuario u ON u.id = i.usuario_id
            LEFT JOIN asistencia a ON a.inscripcion_id = i.id
            """;

    private static Inscripcion mapear(ResultSet rs) throws SQLException {
        return new Inscripcion(rs.getInt("id"), rs.getInt("evento_id"), rs.getInt("usuario_id"),
                rs.getString("titulo"), rs.getString("participante"), rs.getString("correo"),
                rs.getString("estado"), rs.getString("fecha"), rs.getString("inicio_evento"),
                rs.getBoolean("asistio"));
    }

    /** Un cero en cualquiera de los filtros significa "todos". */
    public List<Inscripcion> buscar(Connection con, int usuarioId, int eventoId, int organizadorId)
            throws SQLException {
        StringBuilder sql = new StringBuilder(SELECCION).append(" WHERE 1 = 1");
        List<Object> parametros = new ArrayList<>();
        if (usuarioId > 0) {
            sql.append(" AND i.usuario_id = ?");
            parametros.add(usuarioId);
        }
        if (eventoId > 0) {
            sql.append(" AND i.evento_id = ?");
            parametros.add(eventoId);
        }
        if (organizadorId > 0) {
            sql.append(" AND e.organizador_id = ?");
            parametros.add(organizadorId);
        }
        sql.append(" ORDER BY e.inicio DESC, participante");
        return BaseDatos.lista(con, sql.toString(), InscripcionDao::mapear, parametros.toArray());
    }

    public Optional<Inscripcion> porId(Connection con, int id) throws SQLException {
        return BaseDatos.uno(con, SELECCION + " WHERE i.id = ?", InscripcionDao::mapear, id);
    }

    public Optional<Inscripcion> de(Connection con, int eventoId, int usuarioId) throws SQLException {
        return BaseDatos.uno(con, SELECCION + " WHERE i.evento_id = ? AND i.usuario_id = ?",
                InscripcionDao::mapear, eventoId, usuarioId);
    }

    public int crear(Connection con, int eventoId, int usuarioId) throws SQLException {
        return BaseDatos.insertar(con, "INSERT INTO inscripcion (evento_id, usuario_id) VALUES (?,?)",
                eventoId, usuarioId);
    }

    public void reactivar(Connection con, int id) throws SQLException {
        BaseDatos.actualizar(con, """
                UPDATE inscripcion SET estado = 'CONFIRMADA', inscrito_en = CURRENT_TIMESTAMP, cancelado_en = NULL
                WHERE id = ?""", id);
    }

    public void cancelar(Connection con, int id) throws SQLException {
        BaseDatos.actualizar(con,
                "UPDATE inscripcion SET estado = 'CANCELADA', cancelado_en = CURRENT_TIMESTAMP WHERE id = ?", id);
    }
}
