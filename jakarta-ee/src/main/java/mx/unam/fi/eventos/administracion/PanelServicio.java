package mx.unam.fi.eventos.administracion;

import mx.unam.fi.eventos.comun.BaseDatos;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PanelServicio {

    public Map<String, Object> indicadores() {
        return BaseDatos.leer(con -> {
            LocalDateTime ahora = LocalDateTime.now();
            Map<String, Object> datos = new LinkedHashMap<>();
            datos.put("Usuarios", BaseDatos.entero(con, "SELECT COUNT(*) FROM usuario"));
            datos.put("Eventos", BaseDatos.entero(con, "SELECT COUNT(*) FROM evento"));
            datos.put("Publicados", BaseDatos.entero(con, "SELECT COUNT(*) FROM evento WHERE estado = 'PUBLICADO'"));
            datos.put("Próximos", BaseDatos.entero(con,
                    "SELECT COUNT(*) FROM evento WHERE estado = 'PUBLICADO' AND inicio > ?", ahora));
            datos.put("Finalizados", BaseDatos.entero(con,
                    "SELECT COUNT(*) FROM evento WHERE estado = 'PUBLICADO' AND fin < ?", ahora));
            datos.put("Inscripciones activas", BaseDatos.entero(con,
                    "SELECT COUNT(*) FROM inscripcion WHERE estado = 'CONFIRMADA'"));
            datos.put("Asistencias", BaseDatos.entero(con, "SELECT COUNT(*) FROM asistencia"));
            int esperados = BaseDatos.entero(con, """
                    SELECT COUNT(*) FROM inscripcion i JOIN evento e ON e.id = i.evento_id
                    WHERE i.estado = 'CONFIRMADA' AND e.estado = 'PUBLICADO' AND e.inicio <= ?""", ahora);
            int asistieron = BaseDatos.entero(con, """
                    SELECT COUNT(*) FROM asistencia a JOIN inscripcion i ON i.id = a.inscripcion_id
                    JOIN evento e ON e.id = i.evento_id WHERE e.estado = 'PUBLICADO'""");
            datos.put("Tasa de asistencia", esperados == 0 ? "Sin datos" : (asistieron * 100 / esperados) + " %");
            return datos;
        });
    }

    public List<String[]> actividadReciente() {
        return BaseDatos.leer(con -> BaseDatos.lista(con, """
                SELECT DATE_FORMAT(a.fecha, '%d/%m/%Y %H:%i'), COALESCE(u.correo, '-'), a.accion,
                  CONCAT(a.entidad, ' #', a.entidad_id)
                FROM auditoria a LEFT JOIN usuario u ON u.id = a.usuario_id
                ORDER BY a.id DESC LIMIT 15""",
                rs -> new String[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4)}));
    }
}
