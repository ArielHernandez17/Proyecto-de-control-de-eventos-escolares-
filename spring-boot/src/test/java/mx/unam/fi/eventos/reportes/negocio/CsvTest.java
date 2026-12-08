package mx.unam.fi.eventos.reportes.negocio;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvTest {
    @Test
    void duplicaComillas() {
        assertEquals("\"a \"\"b\"\"\"", Csv.celda("a \"b\""));
    }

    @Test
    void neutralizaFormulas() {
        assertEquals("\"'=1+1\"", Csv.celda("=1+1"));
    }

    @Test
    void generaEncabezadoYFilas() {
        String csv = Csv.generar(List.of("A", "B"), List.of(List.of("1", "2")));
        assertTrue(csv.endsWith("\"A\",\"B\"\r\n\"1\",\"2\"\r\n"));
    }
}
