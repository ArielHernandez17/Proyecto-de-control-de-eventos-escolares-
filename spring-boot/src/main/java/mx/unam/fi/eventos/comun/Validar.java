package mx.unam.fi.eventos.comun;

public final class Validar {
    /** Longitud mínima de una contraseña. */
    public static final int PASSWORD_MINIMA = 8;
    /** BCrypt solo considera los primeros 72 bytes, por lo que no se aceptan contraseñas más largas. */
    public static final int PASSWORD_MAXIMA_BYTES = 72;

    private Validar() {
    }

    public static String texto(String valor, String campo, int maximo) {
        String limpio = valor == null ? "" : valor.trim();
        if (limpio.isEmpty() || limpio.length() > maximo) {
            throw new ReglaNegocioException(campo + " es obligatorio (máximo " + maximo + " caracteres).");
        }
        return limpio;
    }

    public static String correo(String valor) {
        String limpio = texto(valor, "El correo", 150).toLowerCase();
        if (!limpio.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new ReglaNegocioException("El correo no tiene un formato válido.");
        }
        return limpio;
    }

    public static String password(String valor) {
        if (valor == null || valor.length() < PASSWORD_MINIMA
                || valor.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > PASSWORD_MAXIMA_BYTES) {
            throw new ReglaNegocioException("La contraseña debe tener entre " + PASSWORD_MINIMA + " y "
                    + PASSWORD_MAXIMA_BYTES + " caracteres.");
        }
        return valor;
    }

    public static void que(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new ReglaNegocioException(mensaje);
        }
    }
}
