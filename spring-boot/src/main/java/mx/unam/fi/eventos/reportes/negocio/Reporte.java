package mx.unam.fi.eventos.reportes.negocio;

import java.util.List;

public record Reporte(List<String> encabezados, List<List<String>> filas) {
}
