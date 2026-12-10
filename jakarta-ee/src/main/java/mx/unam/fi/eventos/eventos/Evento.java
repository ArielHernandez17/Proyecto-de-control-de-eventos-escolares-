package mx.unam.fi.eventos.eventos;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Evento {
    private static final DateTimeFormatter LEGIBLE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private int id;
    private int categoriaId;
    private int organizadorId;
    private String titulo;
    private String descripcion;
    private String ubicacion;
    private LocalDateTime inicio;
    private LocalDateTime fin;
    private int cupoMaximo;
    private String estado = EstadoEvento.BORRADOR;
    private String categoria;
    private String organizador;
    private int inscritos;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCategoriaId() { return categoriaId; }
    public void setCategoriaId(int categoriaId) { this.categoriaId = categoriaId; }
    public int getOrganizadorId() { return organizadorId; }
    public void setOrganizadorId(int organizadorId) { this.organizadorId = organizadorId; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }
    public LocalDateTime getInicio() { return inicio; }
    public void setInicio(LocalDateTime inicio) { this.inicio = inicio; }
    public LocalDateTime getFin() { return fin; }
    public void setFin(LocalDateTime fin) { this.fin = fin; }
    public int getCupoMaximo() { return cupoMaximo; }
    public void setCupoMaximo(int cupoMaximo) { this.cupoMaximo = cupoMaximo; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getOrganizador() { return organizador; }
    public void setOrganizador(String organizador) { this.organizador = organizador; }
    public int getInscritos() { return inscritos; }
    public void setInscritos(int inscritos) { this.inscritos = inscritos; }

    public int getDisponibles() { return Math.max(0, cupoMaximo - inscritos); }
    public boolean isPublicado() { return EstadoEvento.PUBLICADO.equals(estado); }
    public boolean isCancelado() { return EstadoEvento.CANCELADO.equals(estado); }
    public boolean isIniciado() { return inicio != null && !inicio.isAfter(LocalDateTime.now()); }
    public boolean isFinalizado() { return fin != null && fin.isBefore(LocalDateTime.now()); }
    public String getInicioTexto() { return inicio == null ? "" : inicio.format(LEGIBLE); }
    public String getFinTexto() { return fin == null ? "" : fin.format(LEGIBLE); }
    /** Formato que espera un campo datetime-local de HTML. */
    public String getInicioCampo() { return inicio == null ? "" : inicio.withSecond(0).withNano(0).toString(); }
    public String getFinCampo() { return fin == null ? "" : fin.withSecond(0).withNano(0).toString(); }
    public String getSituacion() {
        if (isCancelado()) return "Cancelado";
        if (!isPublicado()) return "Borrador";
        if (isFinalizado()) return "Finalizado";
        if (isIniciado()) return "En curso";
        return getDisponibles() == 0 ? "Cupo lleno" : "Disponible";
    }
}
