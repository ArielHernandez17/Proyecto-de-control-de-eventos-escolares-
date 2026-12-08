USE gestion_eventos_academicos;
SHOW TABLES;
-- G1: ningún valor debe ser legible; todos inician con $2a$
SELECT correo, password FROM usuario;
-- Cupo y ocupación por evento
SELECT e.titulo, e.cupo_maximo, COUNT(i.id) AS inscritos
FROM evento e LEFT JOIN inscripcion i ON i.evento_id = e.id AND i.estado = 'CONFIRMADA'
GROUP BY e.id;
-- Debe devolver cero filas (sin duplicados)
SELECT evento_id, usuario_id FROM inscripcion GROUP BY evento_id, usuario_id HAVING COUNT(*) > 1;
SELECT * FROM auditoria ORDER BY fecha DESC LIMIT 20;
