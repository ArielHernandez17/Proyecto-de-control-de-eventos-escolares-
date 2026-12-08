package mx.unam.fi.eventos.usuarios.persistencia;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class RolConverter implements AttributeConverter<Rol, Integer> {
    @Override
    public Integer convertToDatabaseColumn(Rol rol) {
        return rol.getId();
    }

    @Override
    public Rol convertToEntityAttribute(Integer id) {
        for (Rol rol : Rol.values()) {
            if (rol.getId() == id) {
                return rol;
            }
        }
        throw new IllegalStateException("Rol desconocido: " + id);
    }
}
