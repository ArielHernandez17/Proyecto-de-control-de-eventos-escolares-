package mx.unam.fi.eventos.comun;

import java.sql.Connection;
import java.sql.SQLException;

public final class Auditoria {
    private Auditoria() {
    }

    public static void registrar(Connection con, int usuarioId, String accion, String entidad, int entidadId)
            throws SQLException {
        BaseDatos.actualizar(con, "INSERT INTO auditoria (usuario_id, accion, entidad, entidad_id) VALUES (?,?,?,?)",
                usuarioId, accion, entidad, entidadId);
    }
}
