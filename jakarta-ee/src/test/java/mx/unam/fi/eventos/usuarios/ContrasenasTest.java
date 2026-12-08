package mx.unam.fi.eventos.usuarios;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ContrasenasTest {
    @Test
    void guardaHashYNoElTexto() {
        String hash = Contrasenas.proteger("Demo2026!");
        assertTrue(hash.startsWith("$2a$12$"));
        assertFalse(hash.contains("Demo2026!"));
    }

    @Test
    void usaSalDistintaCadaVez() {
        assertNotEquals(Contrasenas.proteger("Demo2026!"), Contrasenas.proteger("Demo2026!"));
    }

    @Test
    void verifica() {
        String hash = Contrasenas.proteger("Demo2026!");
        assertTrue(Contrasenas.coincide("Demo2026!", hash));
        assertFalse(Contrasenas.coincide("otra", hash));
        assertFalse(Contrasenas.coincide("Demo2026!", "Demo2026!"));
    }
}
