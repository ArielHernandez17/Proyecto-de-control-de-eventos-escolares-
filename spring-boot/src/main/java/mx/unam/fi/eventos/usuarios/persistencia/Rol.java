package mx.unam.fi.eventos.usuarios.persistencia;

public enum Rol {
    ADMINISTRADOR(1), ORGANIZADOR(2), PARTICIPANTE(3);

    private final int id;

    Rol(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }
}
