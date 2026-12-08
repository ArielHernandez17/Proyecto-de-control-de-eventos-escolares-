package mx.unam.fi.eventos.usuarios;

import org.mindrot.jbcrypt.BCrypt;

/** Corrección de G1: solo se almacena el hash BCrypt, con sal aleatoria por contraseña. */
public final class Contrasenas {
    private static final int COSTO = 12;

    private Contrasenas() {
    }

    public static String proteger(String plano) {
        return BCrypt.hashpw(plano, BCrypt.gensalt(COSTO));
    }

    public static boolean coincide(String plano, String hash) {
        return plano != null && hash != null && hash.startsWith("$2a$") && BCrypt.checkpw(plano, hash);
    }
}
