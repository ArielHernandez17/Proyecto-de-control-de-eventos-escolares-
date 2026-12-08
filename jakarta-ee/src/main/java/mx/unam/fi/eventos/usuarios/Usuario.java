package mx.unam.fi.eventos.usuarios;

import java.io.Serializable;

/** Usuario sin la contraseña, para poder guardarlo en la sesión. */
public class Usuario implements Serializable {
    private final int id;
    private final String nombre;
    private final String apellidos;
    private final String correo;
    private final Rol rol;
    private final boolean activo;

    public Usuario(int id, String nombre, String apellidos, String correo, Rol rol, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.correo = correo;
        this.rol = rol;
        this.activo = activo;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getApellidos() { return apellidos; }
    public String getCorreo() { return correo; }
    public Rol getRol() { return rol; }
    public boolean isActivo() { return activo; }
    public boolean isAdministrador() { return rol == Rol.ADMINISTRADOR; }
    public boolean isGestor() { return rol != Rol.PARTICIPANTE; }
}
