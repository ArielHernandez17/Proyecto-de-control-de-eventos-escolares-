package mx.unam.fi.eventos.usuarios.persistencia;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByCorreo(String correo);

    List<Usuario> findAllByOrderByApellidosAscNombreAsc();
}
