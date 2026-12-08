package mx.unam.fi.eventos.eventos;

import mx.unam.fi.eventos.comun.ReglaNegocioException;
import mx.unam.fi.eventos.usuarios.Rol;
import mx.unam.fi.eventos.usuarios.Usuario;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class EventoServicioTest {
    private static Evento valido() {
        Evento e = new Evento();
        e.setTitulo("Taller");
        e.setDescripcion("Descripción");
        e.setUbicacion("Aula");
        e.setCategoriaId(1);
        e.setCupoMaximo(10);
        e.setInicio(LocalDateTime.now().plusDays(1));
        e.setFin(LocalDateTime.now().plusDays(1).plusHours(1));
        return e;
    }

    private static Usuario usuario(int id, Rol rol) {
        return new Usuario(id, "Demo", "Demo", "demo@demo.local", rol, true);
    }

    @Test
    void aceptaEventoValido() {
        assertDoesNotThrow(() -> EventoServicio.validar(valido()));
    }

    @Test
    void rechazaFinAnteriorAlInicio() {
        Evento e = valido();
        e.setFin(e.getInicio().minusMinutes(1));
        assertThrows(ReglaNegocioException.class, () -> EventoServicio.validar(e));
    }

    @Test
    void rechazaCupoCero() {
        Evento e = valido();
        e.setCupoMaximo(0);
        assertThrows(ReglaNegocioException.class, () -> EventoServicio.validar(e));
    }

    @Test
    void soloAdministradorOPropietarioAdministran() {
        Evento e = valido();
        e.setOrganizadorId(2);
        assertTrue(EventoServicio.puedeAdministrar(usuario(1, Rol.ADMINISTRADOR), e));
        assertTrue(EventoServicio.puedeAdministrar(usuario(2, Rol.ORGANIZADOR), e));
        assertFalse(EventoServicio.puedeAdministrar(usuario(9, Rol.ORGANIZADOR), e));
        assertFalse(EventoServicio.puedeAdministrar(usuario(2, Rol.PARTICIPANTE), e));
    }
}
