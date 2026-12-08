-- DATOS DE DEMOSTRACIÓN (ficticios). Contraseña de las tres cuentas: Demo2026!
USE gestion_eventos_academicos;
INSERT INTO usuario (id, rol_id, nombre, apellidos, correo, password) VALUES
 (1,1,'Admin','Demostración','admin@demo.local','$2a$10$YmR0qIpKPaMiPUO7TTRsh.4eEqgmJi4g7QffUQFrYpQnpQjyaYWdK'),
 (2,2,'Organizador','Demostración','organizador@demo.local','$2a$10$YmR0qIpKPaMiPUO7TTRsh.4eEqgmJi4g7QffUQFrYpQnpQjyaYWdK'),
 (3,3,'Participante','Demostración','participante@demo.local','$2a$10$YmR0qIpKPaMiPUO7TTRsh.4eEqgmJi4g7QffUQFrYpQnpQjyaYWdK');
INSERT INTO categoria (id, nombre) VALUES
 (1,'Congreso'),(2,'Seminario'),(3,'Taller'),(4,'Conferencia'),(5,'Simposio'),(6,'Curso'),(7,'Jornada académica'),(8,'Actividad universitaria');
-- Fechas relativas al día de ejecución para que siempre haya eventos próximos.
INSERT INTO evento (id, categoria_id, organizador_id, titulo, descripcion, ubicacion, inicio, fin, cupo_maximo, estado) VALUES
 (1,3,2,'[DEMO] Taller de Git','Evento de demostración sobre control de versiones.','Laboratorio demo 1',NOW() + INTERVAL 10 DAY,NOW() + INTERVAL 10 DAY + INTERVAL 3 HOUR,25,'PUBLICADO'),
 (2,4,2,'[DEMO] Conferencia de seguridad web','Evento de demostración con cupo reducido.','Auditorio demo',NOW() + INTERVAL 20 DAY,NOW() + INTERVAL 20 DAY + INTERVAL 2 HOUR,2,'PUBLICADO'),
 (3,2,2,'[DEMO] Seminario en borrador','Evento de demostración aún no publicado.','Aula demo',NOW() + INTERVAL 30 DAY,NOW() + INTERVAL 30 DAY + INTERVAL 2 HOUR,40,'BORRADOR'),
 (4,1,2,'[DEMO] Congreso finalizado','Evento de demostración que ya terminó.','Sala demo',NOW() - INTERVAL 15 DAY,NOW() - INTERVAL 15 DAY + INTERVAL 4 HOUR,100,'PUBLICADO');
INSERT INTO inscripcion (id, evento_id, usuario_id) VALUES (1,4,3);
INSERT INTO asistencia (inscripcion_id, registrada_por) VALUES (1,2);
