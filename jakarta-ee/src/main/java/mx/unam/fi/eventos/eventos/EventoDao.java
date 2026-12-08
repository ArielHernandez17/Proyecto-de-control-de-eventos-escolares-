package mx.unam.fi.eventos.eventos;

import mx.unam.fi.eventos.comun.BaseDatos;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EventoDao {
    private static final String SELECCION = """
            SELECT e.*, c.nombre AS categoria, CONCAT(u.nombre, ' ', u.apellidos) AS organizador,
              (SELECT COUNT(*) FROM inscripcion i WHERE i.evento_id = e.id AND i.estado = 'CONFIRMADA') AS inscritos
            FROM evento e
            JOIN categoria c ON c.id = e.categoria_id
            JOIN usuario u ON u.id = e.organizador_id
            """;

    private static Evento mapear(ResultSet rs) throws SQLException {
        Evento e = new Evento();
        e.setId(rs.getInt("id"));
        e.setCategoriaId(rs.getInt("categoria_id"));
        e.setOrganizadorId(rs.getInt("organizador_id"));
        e.setTitulo(rs.getString("titulo"));
        e.setDescripcion(rs.getString("descripcion"));
        e.setUbicacion(rs.getString("ubicacion"));
        e.setInicio(rs.getObject("inicio", LocalDateTime.class));
        e.setFin(rs.getObject("fin", LocalDateTime.class));
        e.setCupoMaximo(rs.getInt("cupo_maximo"));
        e.setEstado(rs.getString("estado"));
        e.setCategoria(rs.getString("categoria"));
        e.setOrganizador(rs.getString("organizador"));
        e.setInscritos(rs.getInt("inscritos"));
        return e;
    }

    public List<Evento> buscar(Connection con, FiltroEventos filtro) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECCION).append(" WHERE 1 = 1");
        List<Object> parametros = new ArrayList<>();
        if (filtro.texto() != null && !filtro.texto().isBlank()) {
            sql.append(" AND (e.titulo LIKE ? OR e.ubicacion LIKE ?)");
            String patron = "%" + filtro.texto().trim() + "%";
            parametros.add(patron);
            parametros.add(patron);
        }
        if (filtro.categoriaId() > 0) {
            sql.append(" AND e.categoria_id = ?");
            parametros.add(filtro.categoriaId());
        }
        if (filtro.soloProximos()) {
            sql.append(" AND e.inicio > ?");
            parametros.add(LocalDateTime.now());
        }
        if (filtro.soloPublicados()) {
            sql.append(" AND e.estado = 'PUBLICADO'");
        }
        if (filtro.organizadorId() > 0) {
            sql.append(" AND e.organizador_id = ?");
            parametros.add(filtro.organizadorId());
        }
        sql.append(" ORDER BY e.inicio");
        return BaseDatos.lista(con, sql.toString(), EventoDao::mapear, parametros.toArray());
    }

    public Optional<Evento> porId(Connection con, int id) throws SQLException {
        return BaseDatos.uno(con, SELECCION + " WHERE e.id = ?", EventoDao::mapear, id);
    }

    /** Bloquea la fila hasta terminar la transacción para que el cupo no se exceda. */
    public void bloquear(Connection con, int id) throws SQLException {
        BaseDatos.lista(con, "SELECT id FROM evento WHERE id = ? FOR UPDATE", rs -> rs.getInt(1), id);
    }

    public int crear(Connection con, Evento e) throws SQLException {
        return BaseDatos.insertar(con, """
                INSERT INTO evento (categoria_id, organizador_id, titulo, descripcion, ubicacion, inicio, fin, cupo_maximo)
                VALUES (?,?,?,?,?,?,?,?)""",
                e.getCategoriaId(), e.getOrganizadorId(), e.getTitulo(), e.getDescripcion(), e.getUbicacion(),
                e.getInicio(), e.getFin(), e.getCupoMaximo());
    }

    public void actualizar(Connection con, Evento e) throws SQLException {
        BaseDatos.actualizar(con, """
                UPDATE evento SET categoria_id = ?, titulo = ?, descripcion = ?, ubicacion = ?, inicio = ?,
                  fin = ?, cupo_maximo = ? WHERE id = ?""",
                e.getCategoriaId(), e.getTitulo(), e.getDescripcion(), e.getUbicacion(), e.getInicio(),
                e.getFin(), e.getCupoMaximo(), e.getId());
    }

    public void cambiarEstado(Connection con, int id, String estado) throws SQLException {
        BaseDatos.actualizar(con, "UPDATE evento SET estado = ? WHERE id = ?", estado, id);
    }

    public void eliminar(Connection con, int id) throws SQLException {
        BaseDatos.actualizar(con, "DELETE FROM evento WHERE id = ?", id);
    }

    public int totalInscripciones(Connection con, int eventoId) throws SQLException {
        return BaseDatos.entero(con, "SELECT COUNT(*) FROM inscripcion WHERE evento_id = ?", eventoId);
    }

    public List<Categoria> categorias(Connection con) throws SQLException {
        return BaseDatos.lista(con, "SELECT id, nombre FROM categoria ORDER BY nombre",
                rs -> new Categoria(rs.getInt(1), rs.getString(2)));
    }
}
