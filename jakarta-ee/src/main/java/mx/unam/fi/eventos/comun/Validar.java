package mx.unam.fi.eventos.comun;

public final class Validar {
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
        // BCrypt solo considera los primeros 72 bytes.
        if (valor == null || valor.length() < 8 || valor.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new ReglaNegocioException("La contraseña debe tener entre 8 y 72 caracteres.");
        }
        return valor;
    }

    public static void que(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new ReglaNegocioException(mensaje);
        }
    }
}
