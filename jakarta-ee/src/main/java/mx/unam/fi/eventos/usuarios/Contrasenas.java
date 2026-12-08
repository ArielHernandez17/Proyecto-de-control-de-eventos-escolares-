package mx.unam.fi.eventos.usuarios;

/**
 * LÍNEA BASE v0 - hallazgo G1 reproducido a propósito con fines académicos:
 * la contraseña se guarda y compara en texto plano. Solo datos de demostración.
 */
public final class Contrasenas {
    private Contrasenas() {
    }

    public static String proteger(String plano) {
        return plano;
    }

    public static boolean coincide(String plano, String guardada) {
        return plano != null && plano.equals(guardada);
    }
}
