package mx.unam.fi.eventos.seguridad;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** G1 en la migración: Spring debe aceptar los hashes de database/data.sql (creados con jBCrypt). */
class CompatibilidadHashTest {
    private static final String HASH_DEMO = "$2a$10$YmR0qIpKPaMiPUO7TTRsh.4eEqgmJi4g7QffUQFrYpQnpQjyaYWdK";

    @Test
    void aceptaHashDeLaBaseCompartida() {
        BCryptPasswordEncoder codificador = new BCryptPasswordEncoder(12);
        assertTrue(codificador.matches("Demo2026!", HASH_DEMO));
        assertFalse(codificador.matches("otra", HASH_DEMO));
    }
}
