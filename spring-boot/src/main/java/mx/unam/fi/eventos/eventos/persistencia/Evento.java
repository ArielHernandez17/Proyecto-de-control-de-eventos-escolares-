package mx.unam.fi.eventos.eventos.persistencia;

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
import org.hibernate.annotations.Formula;

@Entity
@Table(name = "evento")
public class Evento {
    private static final DateTimeFormatter LEGIBLE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @ManyToOne
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;
    @ManyToOne
    @JoinColumn(name = "organizador_id")
    private Usuario organizador;
    private String titulo;
    private String descripcion;
    private String ubicacion;
    private LocalDateTime inicio;
    private LocalDateTime fin;
    @Column(name = "cupo_maximo")
    private int cupoMaximo;
    private String estado = EstadoEvento.BORRADOR;
    /** Solo para mostrar. La regla de cupo se comprueba con una consulta después del bloqueo. */
    @Formula("(SELECT COUNT(*) FROM inscripcion i WHERE i.evento_id = id AND i.estado = 'CONFIRMADA')")
    private int inscritos;

    protected Evento() {
    }

    public Evento(Usuario organizador) {
        this.organizador = organizador;
    }

    public void actualizar(Categoria nuevaCategoria, String nuevoTitulo, String nuevaDescripcion,
                           String nuevaUbicacion, LocalDateTime nuevoInicio, LocalDateTime nuevoFin, int cupo) {
        this.categoria = nuevaCategoria;
        this.titulo = nuevoTitulo;
        this.descripcion = nuevaDescripcion;
        this.ubicacion = nuevaUbicacion;
        this.inicio = nuevoInicio;
        this.fin = nuevoFin;
        this.cupoMaximo = cupo;
    }

    public void cambiarEstado(String nuevoEstado) { this.estado = nuevoEstado; }

    public Integer getId() { return id; }
    public Categoria getCategoria() { return categoria; }
    public Usuario getOrganizador() { return organizador; }
    public String getTitulo() { return titulo; }
    public String getDescripcion() { return descripcion; }
    public String getUbicacion() { return ubicacion; }
    public LocalDateTime getInicio() { return inicio; }
    public LocalDateTime getFin() { return fin; }
    public int getCupoMaximo() { return cupoMaximo; }
    public int getInscritos() { return inscritos; }
    public int getDisponibles() { return Math.max(0, cupoMaximo - inscritos); }
    public boolean isPublicado() { return EstadoEvento.PUBLICADO.equals(estado); }
    public boolean isCancelado() { return EstadoEvento.CANCELADO.equals(estado); }
    public boolean isIniciado() { return inicio != null && !inicio.isAfter(LocalDateTime.now()); }
    public boolean isFinalizado() { return fin != null && fin.isBefore(LocalDateTime.now()); }
    public String getInicioTexto() { return inicio == null ? "" : inicio.format(LEGIBLE); }
    public String getFinTexto() { return fin == null ? "" : fin.format(LEGIBLE); }
    public String getSituacion() {
        if (isCancelado()) return "Cancelado";
        if (!isPublicado()) return "Borrador";
        if (isFinalizado()) return "Finalizado";
        if (isIniciado()) return "En curso";
        return getDisponibles() == 0 ? "Cupo lleno" : "Disponible";
    }
}
