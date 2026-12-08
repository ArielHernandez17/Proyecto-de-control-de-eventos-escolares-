package mx.unam.fi.eventos.reportes.presentacion;

import java.nio.charset.StandardCharsets;
import java.util.List;
import mx.unam.fi.eventos.comun.Mensajes;
import mx.unam.fi.eventos.eventos.negocio.EventoServicio;
import mx.unam.fi.eventos.reportes.negocio.Csv;
import mx.unam.fi.eventos.reportes.negocio.Reporte;
import mx.unam.fi.eventos.reportes.negocio.ReporteServicio;
import mx.unam.fi.eventos.seguridad.UsuarioPrincipal;
import mx.unam.fi.eventos.usuarios.persistencia.Usuario;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ReportesController {
    private static final List<String> TIPOS = List.of("eventos", "participantes", "inscripciones", "asistencia");
    private final ReporteServicio reportes;
    private final EventoServicio eventos;

    public ReportesController(ReporteServicio reportes, EventoServicio eventos) {
        this.reportes = reportes;
        this.eventos = eventos;
    }

    @GetMapping(value = "/gestion/reportes", params = "formato=csv")
    public ResponseEntity<byte[]> exportar(@AuthenticationPrincipal UsuarioPrincipal principal,
                                           @RequestParam(name = "tipo", required = false) String tipo,
                                           @RequestParam(name = "evento", required = false) Integer evento) {
        String elegido = valido(tipo);
        Reporte reporte = reportes.generar(elegido, Mensajes.numero(evento), principal.usuario());
        byte[] cuerpo = Csv.generar(reporte.encabezados(), reporte.filas()).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte-" + elegido + ".csv")
                .body(cuerpo);
    }

    @GetMapping("/gestion/reportes")
    public String ver(@AuthenticationPrincipal UsuarioPrincipal principal,
                      @RequestParam(name = "tipo", required = false) String tipo,
                      @RequestParam(name = "evento", required = false) Integer evento, Model modelo) {
        Usuario usuario = principal.usuario();
        String elegido = valido(tipo);
        modelo.addAttribute("tipo", elegido);
        modelo.addAttribute("tipos", TIPOS);
        modelo.addAttribute("eventoElegido", Mensajes.numero(evento));
        modelo.addAttribute("reporte", reportes.generar(elegido, Mensajes.numero(evento), usuario));
        modelo.addAttribute("eventos",
                eventos.buscar("", 0, false, false, usuario.isAdministrador() ? 0 : usuario.getId()));
        return "reportes";
    }

    private static String valido(String tipo) {
        return tipo != null && TIPOS.contains(tipo) ? tipo : "eventos";
    }
}
