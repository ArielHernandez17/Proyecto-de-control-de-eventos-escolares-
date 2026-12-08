package mx.unam.fi.eventos.eventos.persistencia;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EventoRepository extends JpaRepository<Evento, Integer> {
    @Query("""
            select e from Evento e
            where (:texto = '' or e.titulo like concat('%', :texto, '%') or e.ubicacion like concat('%', :texto, '%'))
              and (:categoria = 0 or e.categoria.id = :categoria)
              and e.inicio > :desde
              and (:soloPublicados = false or e.estado = 'PUBLICADO')
              and (:organizador = 0 or e.organizador.id = :organizador)
            order by e.inicio""")
    List<Evento> buscar(@Param("texto") String texto, @Param("categoria") int categoria,
                        @Param("desde") LocalDateTime desde, @Param("soloPublicados") boolean soloPublicados,
                        @Param("organizador") int organizador);

    /** Bloquea la fila hasta terminar la transacción para que el cupo no se exceda. */
    @Query(value = "SELECT id FROM evento WHERE id = :id FOR UPDATE", nativeQuery = true)
    Optional<Integer> bloquear(@Param("id") int id);

    long countByEstado(String estado);

    long countByEstadoAndInicioAfter(String estado, LocalDateTime momento);

    long countByEstadoAndFinBefore(String estado, LocalDateTime momento);
}
