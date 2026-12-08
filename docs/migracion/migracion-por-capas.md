# Migración por capas (borrador para la sección 3 del PIF)

Estado: la versión Spring Boot **todavía no se ha compilado ni ejecutado**. Esta tabla describe el código escrito.

| Capa | Jakarta EE | Spring Boot | Cambio | Justificación |
|---|---|---|---|---|
| Presentación | `web/*Servlet.java`, JSP + JSTL | `*/presentacion/*Controller.java`, Thymeleaf | Un método por operación; parámetros enlazados | Menos código repetido |
| Negocio | `*Servicio.java` con `BaseDatos.transaccion` | `*/negocio/*Servicio.java` con `@Transactional` e inyección por constructor | La transacción se declara | Dependencias explícitas y sustituibles |
| Persistencia | `*Dao.java` con SQL y mapeo manual | `*/persistencia/`: entidades JPA y repositorios | Desaparece el mapeo manual | Menos código; se conserva `FOR UPDATE` para el cupo |
| Seguridad | `FiltroAutenticacion`, `FiltroCsrf`, `Contrasenas` | `seguridad/ConfiguracionSeguridad` y Spring Security | Reglas declarativas | G1, G4 y G7 cubiertos por el marco |

## Reglas de negocio conservadas
Cupo máximo con bloqueo de fila, sin inscripciones duplicadas, cancelación antes del inicio, asistencia
única a partir del inicio, propiedad de eventos por organizador, sin borrar eventos con inscripciones.
Ambas versiones usan las mismas rutas, campos y mensajes para poder verificarlas con `pruebas/humo.py`.

## Diferencias deliberadas
- Si cambia el rol de una cuenta, Spring Boot cierra su sesión; Jakarta aplica el rol nuevo sin cerrarla.
- El acceso fallido redirige a `/login?error` (Spring) en lugar de volver a pintar el formulario.
