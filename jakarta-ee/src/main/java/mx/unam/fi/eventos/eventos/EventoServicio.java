package mx.unam.fi.eventos.eventos;

import mx.unam.fi.eventos.comun.Auditoria;
import mx.unam.fi.eventos.comun.BaseDatos;
import mx.unam.fi.eventos.comun.ReglaNegocioException;
import mx.unam.fi.eventos.comun.Validar;
import mx.unam.fi.eventos.usuarios.Usuario;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class EventoServicio {
    private final EventoDao dao = new EventoDao();

    public List<Evento> buscar(FiltroEventos filtro) {
        return BaseDatos.leer(con -> dao.buscar(con, filtro));
    }

    public List<Categoria> categorias() {
        return BaseDatos.leer(dao::categorias);
    }

    /** Los eventos no publicados solo los ve quien puede administrarlos. */
    public Evento consultar(int id, Usuario usuario) {
        Evento evento = BaseDatos.leer(con -> existente(con, id));
        Validar.que(evento.isPublicado() || puedeAdministrar(usuario, evento), "El evento no está disponible.");
        return evento;
    }

    public Evento paraAdministrar(int id, Usuario usuario) {
        return BaseDatos.leer(con -> propio(con, id, usuario));
    }

    public static boolean puedeAdministrar(Usuario usuario, Evento evento) {
        return usuario.isAdministrador() || (usuario.isGestor() && evento.getOrganizadorId() == usuario.getId());
    }

    public static void validar(Evento e) {
        e.setTitulo(Validar.texto(e.getTitulo(), "El título", 150));
        e.setDescripcion(Validar.texto(e.getDescripcion(), "La descripción", 1000));
        e.setUbicacion(Validar.texto(e.getUbicacion(), "La ubicación", 150));
        Validar.que(e.getCategoriaId() > 0, "Seleccione una categoría.");
        Validar.que(e.getInicio() != null && e.getFin() != null, "Indique inicio y fin.");
        Validar.que(e.getFin().isAfter(e.getInicio()), "El fin debe ser posterior al inicio.");
        Validar.que(e.getCupoMaximo() > 0, "El cupo debe ser mayor que cero.");
    }

    /** Crea el evento si su id es cero; en otro caso lo actualiza. */
    public int guardar(Evento datos, Usuario usuario) {
        Validar.que(usuario.isGestor(), "No tiene permiso para administrar eventos.");
        validar(datos);
        return BaseDatos.transaccion(con -> {
            if (datos.getId() == 0) {
                Validar.que(datos.getInicio().isAfter(LocalDateTime.now()), "El inicio debe ser una fecha futura.");
                datos.setOrganizadorId(usuario.getId());
                int id = dao.crear(con, datos);
                Auditoria.registrar(con, usuario.getId(), "CREAR_EVENTO", "evento", id);
                return id;
            }
            dao.bloquear(con, datos.getId());
            Evento actual = propio(con, datos.getId(), usuario);
            Validar.que(!actual.isCancelado(), "Un evento cancelado no se puede modificar.");
            Validar.que(datos.getCupoMaximo() >= actual.getInscritos(),
                    "El cupo no puede ser menor que los inscritos (" + actual.getInscritos() + ").");
            dao.actualizar(con, datos);
            Auditoria.registrar(con, usuario.getId(), "EDITAR_EVENTO", "evento", datos.getId());
            return datos.getId();
        });
    }

    public void publicar(int id, Usuario usuario, boolean publicar) {
        BaseDatos.transaccion(con -> {
            Evento evento = propio(con, id, usuario);
            Validar.que(!evento.isCancelado(), "El evento está cancelado.");
            Validar.que(!publicar || !evento.isFinalizado(), "No se puede publicar un evento finalizado.");
            dao.cambiarEstado(con, id, publicar ? EstadoEvento.PUBLICADO : EstadoEvento.BORRADOR);
            Auditoria.registrar(con, usuario.getId(), publicar ? "PUBLICAR" : "DESPUBLICAR", "evento", id);
            return null;
        });
    }

    public void cancelar(int id, Usuario usuario) {
        BaseDatos.transaccion(con -> {
            Evento evento = propio(con, id, usuario);
            Validar.que(!evento.isFinalizado(), "No se puede cancelar un evento finalizado.");
            dao.cambiarEstado(con, id, EstadoEvento.CANCELADO);
            Auditoria.registrar(con, usuario.getId(), "CANCELAR_EVENTO", "evento", id);
            return null;
        });
    }

    public void eliminar(int id, Usuario usuario) {
        BaseDatos.transaccion(con -> {
            dao.bloquear(con, id);
            propio(con, id, usuario);
            Validar.que(dao.totalInscripciones(con, id) == 0,
                    "El evento tiene inscripciones: cancélelo en lugar de eliminarlo.");
            dao.eliminar(con, id);
            Auditoria.registrar(con, usuario.getId(), "ELIMINAR_EVENTO", "evento", id);
            return null;
        });
    }

    private Evento existente(Connection con, int id) throws SQLException {
        return dao.porId(con, id).orElseThrow(() -> new ReglaNegocioException("El evento no existe."));
    }

    private Evento propio(Connection con, int id, Usuario usuario) throws SQLException {
        Evento evento = existente(con, id);
        Validar.que(puedeAdministrar(usuario, evento), "Solo puede administrar sus propios eventos.");
        return evento;
    }
}
