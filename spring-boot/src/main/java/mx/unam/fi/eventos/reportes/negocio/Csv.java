package mx.unam.fi.eventos.reportes.negocio;

import java.util.List;
import java.util.stream.Collectors;

public final class Csv {
    private Csv() {
    }

    /** Entrecomilla cada celda y neutraliza fórmulas que Excel ejecutaría. */
    static String celda(String valor) {
        String texto = valor == null ? "" : valor;
        if (!texto.isEmpty() && "=+-@\t\r".indexOf(texto.charAt(0)) >= 0) {
            texto = "'" + texto;
        }
        return "\"" + texto.replace("\"", "\"\"") + "\"";
    }

    public static String generar(List<String> encabezados, List<List<String>> filas) {
        StringBuilder salida = new StringBuilder("﻿").append(linea(encabezados));
        filas.forEach(fila -> salida.append(linea(fila)));
        return salida.toString();
    }

    private static String linea(List<String> celdas) {
        return celdas.stream().map(Csv::celda).collect(Collectors.joining(",")) + "\r\n";
    }
}
