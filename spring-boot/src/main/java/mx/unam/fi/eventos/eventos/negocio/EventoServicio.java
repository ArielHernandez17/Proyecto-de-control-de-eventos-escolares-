package mx.unam.fi.eventos.eventos.negocio;

import java.time.LocalDateTime;
import java.util.List;
import mx.unam.fi.eventos.administracion.negocio.AuditoriaServicio;
import mx.unam.fi.eventos.comun.ReglaNegocioException;
import mx.unam.fi.eventos.comun.Validar;
import mx.unam.fi.eventos.eventos.persistencia.Categoria;
import mx.unam.fi.eventos.eventos.persistencia.CategoriaRepository;
import mx.unam.fi.eventos.eventos.persistencia.Evento;
import mx.unam.fi.eventos.eventos.persistencia.EstadoEvento;
import mx.unam.fi.eventos.eventos.persistencia.EventoRepository;
import mx.unam.fi.eventos.inscripciones.persistencia.EstadoInscripcion;
import mx.unam.fi.eventos.inscripciones.persistencia.InscripcionRepository;
import mx.unam.fi.eventos.usuarios.persistencia.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EventoServicio {
    private static final LocalDateTime SIN_LIMITE = LocalDateTime.of(1900, 1, 1, 0, 0);

    private final EventoRepository eventos;
    private final CategoriaRepository categorias;
    private final InscripcionRepository inscripciones;
    private final AuditoriaServicio auditoria;

    public EventoServicio(EventoRepository eventos, CategoriaRepository categorias,
                          InscripcionRepository inscripciones, AuditoriaServicio auditoria) {
        this.eventos = eventos;
        this.categorias = categorias;
        this.inscripciones = inscripciones;
        this.auditoria = auditoria;
    }

    @Transactional(readOnly = true)
    public List<Evento> buscar(String texto, int categoria, boolean soloProximos, boolean soloPublicados,
                               int organizador) {
        return eventos.buscar(texto == null ? "" : texto.trim(), categoria,
                soloProximos ? LocalDateTime.now() : SIN_LIMITE, soloPublicados, organizador);
    }

    @Transactional(readOnly = true)
    public List<Categoria> categorias() {
        return categorias.findAllByOrderByNombreAsc();
    }

    /** Los eventos no publicados solo los ve quien puede administrarlos. */
    @Transactional(readOnly = true)
    public Evento consultar(int id, Usuario usuario) {
        Evento evento = existente(id);
        Validar.que(evento.isPublicado() || puedeAdministrar(usuario, evento), "El evento no está disponible.");
        return evento;
    }

    @Transactional(readOnly = true)
    public Evento paraAdministrar(int id, Usuario usuario) {
        return propio(id, usuario);
    }

    public static boolean puedeAdministrar(Usuario usuario, Evento evento) {
        return usuario.isAdministrador()
                || (usuario.isGestor() && evento.getOrganizador().getId().equals(usuario.getId()));
    }

    public static void validar(DatosEvento d) {
        Validar.texto(d.titulo(), "El título", 150);
        Validar.texto(d.descripcion(), "La descripción", 1000);
        Validar.texto(d.ubicacion(), "La ubicación", 150);
        Validar.que(d.categoriaId() > 0, "Seleccione una categoría.");
        Validar.que(d.inicio() != null && d.fin() != null, "Indique inicio y fin.");
        Validar.que(d.fin().isAfter(d.inicio()), "El fin debe ser posterior al inicio.");
        Validar.que(d.cupo() > 0, "El cupo debe ser mayor que cero.");
    }

    public void guardar(DatosEvento datos, Usuario usuario) {
        Validar.que(usuario.isGestor(), "No tiene permiso para administrar eventos.");
        validar(datos);
        Categoria categoria = categorias.findById(datos.categoriaId())
                .orElseThrow(() -> new ReglaNegocioException("Seleccione una categoría."));
        boolean nuevo = datos.id() == 0;
        Evento evento;
        if (nuevo) {
            Validar.que(datos.inicio().isAfter(LocalDateTime.now()), "El inicio debe ser una fecha futura.");
            evento = new Evento(usuario);
        } else {
            eventos.bloquear(datos.id());
            evento = propio(datos.id(), usuario);
            Validar.que(!evento.isCancelado(), "Un evento cancelado no se puede modificar.");
            long ocupados = inscripciones.countByEventoIdAndEstado(datos.id(), EstadoInscripcion.CONFIRMADA);
            Validar.que(datos.cupo() >= ocupados,
                    "El cupo no puede ser menor que los inscritos (" + ocupados + ").");
        }
        evento.actualizar(categoria, datos.titulo().trim(), datos.descripcion().trim(), datos.ubicacion().trim(),
                datos.inicio(), datos.fin(), datos.cupo());
        Evento guardado = eventos.save(evento);
        auditoria.registrar(usuario, nuevo ? "CREAR_EVENTO" : "EDITAR_EVENTO", "evento", guardado.getId());
    }

    public void publicar(int id, Usuario usuario, boolean publicar) {
        Evento evento = propio(id, usuario);
        Validar.que(!evento.isCancelado(), "El evento está cancelado.");
        Validar.que(!publicar || !evento.isFinalizado(), "No se puede publicar un evento finalizado.");
        evento.cambiarEstado(publicar ? EstadoEvento.PUBLICADO : EstadoEvento.BORRADOR);
        auditoria.registrar(usuario, publicar ? "PUBLICAR" : "DESPUBLICAR", "evento", id);
    }

    public void cancelar(int id, Usuario usuario) {
        Evento evento = propio(id, usuario);
        Validar.que(!evento.isFinalizado(), "No se puede cancelar un evento finalizado.");
        evento.cambiarEstado(EstadoEvento.CANCELADO);
        auditoria.registrar(usuario, "CANCELAR_EVENTO", "evento", id);
    }

    public void eliminar(int id, Usuario usuario) {
        eventos.bloquear(id);
        Evento evento = propio(id, usuario);
        Validar.que(inscripciones.countByEventoId(id) == 0,
                "El evento tiene inscripciones: cancélelo en lugar de eliminarlo.");
        eventos.delete(evento);
        auditoria.registrar(usuario, "ELIMINAR_EVENTO", "evento", id);
    }

    private Evento existente(int id) {
        return eventos.findById(id).orElseThrow(() -> new ReglaNegocioException("El evento no existe."));
    }

    private Evento propio(int id, Usuario usuario) {
        Evento evento = existente(id);
        Validar.que(puedeAdministrar(usuario, evento), "Solo puede administrar sus propios eventos.");
        return evento;
    }
}
