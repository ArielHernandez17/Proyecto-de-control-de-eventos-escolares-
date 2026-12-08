package mx.unam.fi.eventos.eventos.persistencia;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "categoria")
public class Categoria {
    @Id
    private Integer id;
    private String nombre;

    public Integer getId() { return id; }
    public String getNombre() { return nombre; }
}
