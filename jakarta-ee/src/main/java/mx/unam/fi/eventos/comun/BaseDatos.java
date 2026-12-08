package mx.unam.fi.eventos.comun;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Acceso JDBC: conexiones, transacciones y consultas siempre parametrizadas. */
public final class BaseDatos {

    @FunctionalInterface
    public interface Trabajo<T> {
        T ejecutar(Connection con) throws SQLException;
    }

    @FunctionalInterface
    public interface Mapeador<T> {
        T mapear(ResultSet rs) throws SQLException;
    }

    private BaseDatos() {
    }

    private static String variable(String nombre) {
        String valor = System.getProperty(nombre, System.getenv(nombre));
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException("Falta la variable de entorno " + nombre);
        }
        return valor;
    }

    private static Connection conectar() throws SQLException {
        try {
            Class.forName("org.mariadb.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("No se encontró el controlador de MariaDB", e);
        }
        return DriverManager.getConnection(variable("EVENTOS_DB_URL"),
                variable("EVENTOS_DB_USER"), variable("EVENTOS_DB_PASSWORD"));
    }

    public static <T> T leer(Trabajo<T> trabajo) {
        try (Connection con = conectar()) {
            return trabajo.ejecutar(con);
        } catch (SQLException e) {
            throw new IllegalStateException("Error al consultar la base de datos", e);
        }
    }

    /** Confirma si el trabajo termina; revierte ante cualquier excepción. */
    public static <T> T transaccion(Trabajo<T> trabajo) {
        try (Connection con = conectar()) {
            con.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            con.setAutoCommit(false);
            try {
                T resultado = trabajo.ejecutar(con);
                con.commit();
                return resultado;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error en la transacción", e);
        }
    }

    public static <T> List<T> lista(Connection con, String sql, Mapeador<T> mapeador, Object... parametros)
            throws SQLException {
        try (PreparedStatement ps = preparar(con, sql, parametros); ResultSet rs = ps.executeQuery()) {
            List<T> filas = new ArrayList<>();
            while (rs.next()) {
                filas.add(mapeador.mapear(rs));
            }
            return filas;
        }
    }

    public static <T> Optional<T> uno(Connection con, String sql, Mapeador<T> mapeador, Object... parametros)
            throws SQLException {
        return lista(con, sql, mapeador, parametros).stream().findFirst();
    }

    public static int entero(Connection con, String sql, Object... parametros) throws SQLException {
        return uno(con, sql, rs -> rs.getInt(1), parametros).orElse(0);
    }

    public static int actualizar(Connection con, String sql, Object... parametros) throws SQLException {
        try (PreparedStatement ps = preparar(con, sql, parametros)) {
            return ps.executeUpdate();
        }
    }

    public static int insertar(Connection con, String sql, Object... parametros) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            asignar(ps, parametros);
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                claves.next();
                return claves.getInt(1);
            }
        }
    }

    private static PreparedStatement preparar(Connection con, String sql, Object... parametros)
            throws SQLException {
        PreparedStatement ps = con.prepareStatement(sql);
        asignar(ps, parametros);
        return ps;
    }

    private static void asignar(PreparedStatement ps, Object... parametros) throws SQLException {
        for (int i = 0; i < parametros.length; i++) {
            ps.setObject(i + 1, parametros[i]);
        }
    }
}
