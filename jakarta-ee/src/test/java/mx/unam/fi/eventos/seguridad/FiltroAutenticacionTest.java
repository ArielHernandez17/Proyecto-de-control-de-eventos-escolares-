package mx.unam.fi.eventos.seguridad;

import mx.unam.fi.eventos.usuarios.Rol;
import mx.unam.fi.eventos.usuarios.Usuario;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FiltroAutenticacionTest {
    private static Usuario con(Rol rol) {
        return new Usuario(1, "Demo", "Demo", "demo@demo.local", rol, true);
    }

    @Test
    void rutasPorRol() {
        assertTrue(FiltroAutenticacion.permitido("/admin/panel", con(Rol.ADMINISTRADOR)));
        assertFalse(FiltroAutenticacion.permitido("/admin/panel", con(Rol.ORGANIZADOR)));
        assertTrue(FiltroAutenticacion.permitido("/gestion/eventos", con(Rol.ORGANIZADOR)));
        assertFalse(FiltroAutenticacion.permitido("/gestion/eventos", con(Rol.PARTICIPANTE)));
        assertTrue(FiltroAutenticacion.permitido("/eventos", con(Rol.PARTICIPANTE)));
    }
}
