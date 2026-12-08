package mx.unam.fi.eventos.inscripciones.persistencia;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InscripcionRepository extends JpaRepository<Inscripcion, Integer> {
    /** Un cero en cualquiera de los filtros significa "todos". */
    @EntityGraph(attributePaths = {"evento", "usuario"})
    @Query("""
            select i from Inscripcion i
            where (:usuario = 0 or i.usuario.id = :usuario)
              and (:evento = 0 or i.evento.id = :evento)
              and (:organizador = 0 or i.evento.organizador.id = :organizador)
            order by i.evento.inicio desc, i.usuario.nombre, i.usuario.apellidos""")
    List<Inscripcion> buscar(@Param("usuario") int usuario, @Param("evento") int evento,
                             @Param("organizador") int organizador);

    Optional<Inscripcion> findByEventoIdAndUsuarioId(int eventoId, int usuarioId);

    long countByEventoIdAndEstado(int eventoId, String estado);

    long countByEventoId(int eventoId);

    long countByEstado(String estado);

    @Query("""
            select count(i) from Inscripcion i
            where i.estado = 'CONFIRMADA' and i.evento.estado = 'PUBLICADO' and i.evento.inicio <= :ahora""")
    long esperados(@Param("ahora") LocalDateTime ahora);
}
