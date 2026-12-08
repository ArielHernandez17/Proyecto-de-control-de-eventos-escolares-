package mx.unam.fi.eventos.usuarios.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuario")
public class Usuario implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "rol_id")
    @Convert(converter = RolConverter.class)
    private Rol rol;
    private String nombre;
    private String apellidos;
    private String correo;
    private String password;
    private boolean activo = true;

    protected Usuario() {
    }

    public Usuario(Rol rol, String nombre, String apellidos, String correo, String password) {
        this.rol = rol;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.correo = correo;
        this.password = password;
    }

    public Integer getId() { return id; }
    public Rol getRol() { return rol; }
    public String getNombre() { return nombre; }
    public String getApellidos() { return apellidos; }
    public String getCorreo() { return correo; }
    public String getPassword() { return password; }
    public boolean isActivo() { return activo; }
    public String getNombreCompleto() { return nombre + " " + apellidos; }
    public boolean isAdministrador() { return rol == Rol.ADMINISTRADOR; }
    public boolean isGestor() { return rol != Rol.PARTICIPANTE; }
    public boolean isParticipante() { return rol == Rol.PARTICIPANTE; }

    public void cambiarPassword(String hash) { this.password = hash; }

    public void administrar(Rol nuevoRol, boolean nuevoActivo) {
        this.rol = nuevoRol;
        this.activo = nuevoActivo;
    }
}
