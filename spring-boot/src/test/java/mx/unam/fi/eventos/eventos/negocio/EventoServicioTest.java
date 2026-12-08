package mx.unam.fi.eventos.eventos.negocio;

import mx.unam.fi.eventos.comun.ReglaNegocioException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EventoServicioTest {
    private final LocalDateTime inicio = LocalDateTime.now().plusDays(1);

    private DatosEvento datos(int cupo, LocalDateTime fin) {
        return new DatosEvento(0, "Taller", "Descripción", "Aula", 1, cupo, inicio, fin);
    }

    @Test
    void aceptaEventoValido() {
        assertDoesNotThrow(() -> EventoServicio.validar(datos(10, inicio.plusHours(1))));
    }

    @Test
    void rechazaFinAnteriorAlInicio() {
        assertThrows(ReglaNegocioException.class, () -> EventoServicio.validar(datos(10, inicio.minusMinutes(1))));
    }

    @Test
    void rechazaCupoCero() {
        assertThrows(ReglaNegocioException.class, () -> EventoServicio.validar(datos(0, inicio.plusHours(1))));
    }
}
