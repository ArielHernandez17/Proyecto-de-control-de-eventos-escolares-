package mx.unam.fi.eventos.comun;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidarTest {
    @Test
    void normalizaCorreo() {
        assertEquals("a@demo.local", Validar.correo("  A@Demo.local "));
    }

    @Test
    void rechazaCorreoSinDominio() {
        assertThrows(ReglaNegocioException.class, () -> Validar.correo("a@"));
    }

    @Test
    void exigeLongitudDePassword() {
        assertThrows(ReglaNegocioException.class, () -> Validar.password("corta"));
        assertThrows(ReglaNegocioException.class, () -> Validar.password("x".repeat(73)));
    }
}
