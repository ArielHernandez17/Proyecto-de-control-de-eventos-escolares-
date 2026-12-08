package mx.unam.fi.eventos.asistencia.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AsistenciaRepository extends JpaRepository<Asistencia, Integer> {
    long countByInscripcionId(int inscripcionId);

    @Query("select count(a) from Asistencia a where a.inscripcion.evento.estado = 'PUBLICADO'")
    long enEventosPublicados();
}
