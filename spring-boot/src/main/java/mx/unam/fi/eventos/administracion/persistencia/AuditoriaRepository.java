package mx.unam.fi.eventos.administracion.persistencia;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {
    @EntityGraph(attributePaths = "usuario")
    List<Auditoria> findTop15ByOrderByIdDesc();
}
