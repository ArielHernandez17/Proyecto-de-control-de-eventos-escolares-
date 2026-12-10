package mx.unam.fi.eventos.inscripciones;

/** Fila de lectura que une inscripción, participante, evento y asistencia. */
public class Inscripcion {
    private final int id;
    private final int eventoId;
    private final int usuarioId;
    private final String evento;
    private final String participante;
    private final String correo;
    private final String estado;
    private final String fecha;
    private final String inicioEvento;
    private final boolean asistio;

    public Inscripcion(int id, int eventoId, int usuarioId, String evento, String participante, String correo,
                       String estado, String fecha, String inicioEvento, boolean asistio) {
        this.id = id;
        this.eventoId = eventoId;
        this.usuarioId = usuarioId;
        this.evento = evento;
        this.participante = participante;
        this.correo = correo;
        this.estado = estado;
        this.fecha = fecha;
        this.inicioEvento = inicioEvento;
        this.asistio = asistio;
    }

    public int getId() { return id; }
    public int getEventoId() { return eventoId; }
    public int getUsuarioId() { return usuarioId; }
    public String getEvento() { return evento; }
    public String getParticipante() { return participante; }
    public String getCorreo() { return correo; }
    public String getEstado() { return estado; }
    public String getFecha() { return fecha; }
    public String getInicioEvento() { return inicioEvento; }
    public boolean isAsistio() { return asistio; }
    public boolean isConfirmada() { return EstadoInscripcion.CONFIRMADA.equals(estado); }
}
