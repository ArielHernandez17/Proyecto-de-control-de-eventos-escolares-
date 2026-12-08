package mx.unam.fi.eventos.asistencia;

import mx.unam.fi.eventos.comun.BaseDatos;

import java.sql.Connection;
import java.sql.SQLException;

public class AsistenciaDao {
    public boolean existe(Connection con, int inscripcionId) throws SQLException {
        return BaseDatos.entero(con, "SELECT COUNT(*) FROM asistencia WHERE inscripcion_id = ?", inscripcionId) > 0;
    }

    public void crear(Connection con, int inscripcionId, int registradaPor) throws SQLException {
        BaseDatos.insertar(con, "INSERT INTO asistencia (inscripcion_id, registrada_por) VALUES (?,?)",
                inscripcionId, registradaPor);
    }
}
