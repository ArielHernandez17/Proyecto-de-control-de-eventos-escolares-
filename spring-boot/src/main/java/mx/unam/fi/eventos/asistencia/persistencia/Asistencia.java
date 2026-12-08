package mx.unam.fi.eventos.asistencia.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import mx.unam.fi.eventos.inscripciones.persistencia.Inscripcion;
import mx.unam.fi.eventos.usuarios.persistencia.Usuario;

@Entity
@Table(name = "asistencia")
public class Asistencia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @ManyToOne
    @JoinColumn(name = "inscripcion_id")
    private Inscripcion inscripcion;
    @ManyToOne
    @JoinColumn(name = "registrada_por")
    private Usuario registradaPor;
    @Column(name = "registrada_en")
    private LocalDateTime registradaEn = LocalDateTime.now();

    protected Asistencia() {
    }

    public Asistencia(Inscripcion inscripcion, Usuario registradaPor) {
        this.inscripcion = inscripcion;
        this.registradaPor = registradaPor;
    }
}
