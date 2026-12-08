package mx.unam.fi.eventos.administracion.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import mx.unam.fi.eventos.usuarios.persistencia.Usuario;

@Entity
@Table(name = "auditoria")
public class Auditoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;
    private String accion;
    private String entidad;
    @Column(name = "entidad_id")
    private int entidadId;
    private LocalDateTime fecha = LocalDateTime.now();

    protected Auditoria() {
    }

    public Auditoria(Usuario usuario, String accion, String entidad, int entidadId) {
        this.usuario = usuario;
        this.accion = accion;
        this.entidad = entidad;
        this.entidadId = entidadId;
    }

    public String getFechaTexto() { return fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")); }
    public String getCorreo() { return usuario == null ? "-" : usuario.getCorreo(); }
    public String getAccion() { return accion; }
    public String getRegistro() { return entidad + " #" + entidadId; }
}
