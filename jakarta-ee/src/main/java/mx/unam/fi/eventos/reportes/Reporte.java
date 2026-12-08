package mx.unam.fi.eventos.reportes;

import java.util.List;

public class Reporte {
    private final List<String> encabezados;
    private final List<List<String>> filas;

    public Reporte(List<String> encabezados, List<List<String>> filas) {
        this.encabezados = encabezados;
        this.filas = filas;
    }

    public List<String> getEncabezados() { return encabezados; }
    public List<List<String>> getFilas() { return filas; }
}
