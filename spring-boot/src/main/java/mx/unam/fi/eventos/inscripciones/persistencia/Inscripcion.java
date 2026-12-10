package mx.unam.fi.eventos.inscripciones.persistencia;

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
import mx.unam.fi.eventos.eventos.persistencia.Evento;
import mx.unam.fi.eventos.usuarios.persistencia.Usuario;
import org.hibernate.annotations.Formula;

@Entity
@Table(name = "inscripcion")
public class Inscripcion {
    private static final DateTimeFormatter LEGIBLE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @ManyToOne
    @JoinColumn(name = "evento_id")
    private Evento evento;
    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;
    private String estado = EstadoInscripcion.CONFIRMADA;
    @Column(name = "inscrito_en")
    private LocalDateTime inscritoEn = LocalDateTime.now();
    @Column(name = "cancelado_en")
    private LocalDateTime canceladoEn;
    @Formula("(SELECT COUNT(*) FROM asistencia a WHERE a.inscripcion_id = id)")
    private int asistencias;

    protected Inscripcion() {
    }

    public Inscripcion(Evento evento, Usuario usuario) {
        this.evento = evento;
        this.usuario = usuario;
    }

    public void reactivar() {
        estado = EstadoInscripcion.CONFIRMADA;
        inscritoEn = LocalDateTime.now();
        canceladoEn = null;
    }

    public void cancelar() {
        estado = EstadoInscripcion.CANCELADA;
        canceladoEn = LocalDateTime.now();
    }

    public Integer getId() { return id; }
    public Evento getEvento() { return evento; }
    public Usuario getUsuario() { return usuario; }
    public String getEstado() { return estado; }
    public String getFecha() { return inscritoEn.format(LEGIBLE); }
    public boolean isAsistio() { return asistencias > 0; }
    public boolean isConfirmada() { return EstadoInscripcion.CONFIRMADA.equals(estado); }
}
