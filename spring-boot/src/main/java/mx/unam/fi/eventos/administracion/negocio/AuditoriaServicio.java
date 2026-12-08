package mx.unam.fi.eventos.administracion.negocio;

import mx.unam.fi.eventos.administracion.persistencia.Auditoria;
import mx.unam.fi.eventos.administracion.persistencia.AuditoriaRepository;
import mx.unam.fi.eventos.usuarios.persistencia.Usuario;
import org.springframework.stereotype.Service;

@Service
public class AuditoriaServicio {
    private final AuditoriaRepository repositorio;

    public AuditoriaServicio(AuditoriaRepository repositorio) {
        this.repositorio = repositorio;
    }

    public void registrar(Usuario usuario, String accion, String entidad, int entidadId) {
        repositorio.save(new Auditoria(usuario, accion, entidad, entidadId));
    }
}
