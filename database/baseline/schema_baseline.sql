-- LÍNEA BASE v0 (solo demostración local). Base separada de la versión corregida.
CREATE DATABASE IF NOT EXISTS gestion_eventos_baseline CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gestion_eventos_baseline;

CREATE TABLE rol (
  id INT PRIMARY KEY,
  nombre VARCHAR(20) NOT NULL UNIQUE
);
CREATE TABLE usuario (
  id INT AUTO_INCREMENT PRIMARY KEY,
  rol_id INT NOT NULL,
  nombre VARCHAR(80) NOT NULL,
  apellidos VARCHAR(120) NOT NULL,
  correo VARCHAR(150) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  creado_en DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_usuario_rol FOREIGN KEY (rol_id) REFERENCES rol(id)
);
CREATE TABLE categoria (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(60) NOT NULL UNIQUE,
  descripcion VARCHAR(200)
);
CREATE TABLE evento (
  id INT AUTO_INCREMENT PRIMARY KEY,
  categoria_id INT NOT NULL,
  organizador_id INT NOT NULL,
  titulo VARCHAR(150) NOT NULL,
  descripcion VARCHAR(1000) NOT NULL,
  ubicacion VARCHAR(150) NOT NULL,
  inicio DATETIME NOT NULL,
  fin DATETIME NOT NULL,
  cupo_maximo INT NOT NULL,
  estado VARCHAR(12) NOT NULL DEFAULT 'BORRADOR',
  creado_en DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_evento_categoria FOREIGN KEY (categoria_id) REFERENCES categoria(id),
  CONSTRAINT fk_evento_organizador FOREIGN KEY (organizador_id) REFERENCES usuario(id),
  CONSTRAINT ck_evento_fechas CHECK (fin > inicio),
  CONSTRAINT ck_evento_cupo CHECK (cupo_maximo > 0),
  CONSTRAINT ck_evento_estado CHECK (estado IN ('BORRADOR','PUBLICADO','CANCELADO')),
  INDEX ix_evento_inicio (estado, inicio)
);
CREATE TABLE inscripcion (
  id INT AUTO_INCREMENT PRIMARY KEY,
  evento_id INT NOT NULL,
  usuario_id INT NOT NULL,
  estado VARCHAR(12) NOT NULL DEFAULT 'CONFIRMADA',
  inscrito_en DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  cancelado_en DATETIME NULL,
  CONSTRAINT fk_insc_evento FOREIGN KEY (evento_id) REFERENCES evento(id),
  CONSTRAINT fk_insc_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id),
  CONSTRAINT uq_insc UNIQUE (evento_id, usuario_id),
  CONSTRAINT ck_insc_estado CHECK (estado IN ('CONFIRMADA','CANCELADA'))
);
CREATE TABLE asistencia (
  id INT AUTO_INCREMENT PRIMARY KEY,
  inscripcion_id INT NOT NULL UNIQUE,
  registrada_por INT NOT NULL,
  registrada_en DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_asis_insc FOREIGN KEY (inscripcion_id) REFERENCES inscripcion(id),
  CONSTRAINT fk_asis_usuario FOREIGN KEY (registrada_por) REFERENCES usuario(id)
);
CREATE TABLE auditoria (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  usuario_id INT NULL,
  accion VARCHAR(40) NOT NULL,
  entidad VARCHAR(30) NOT NULL,
  entidad_id INT NOT NULL,
  fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_aud_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id),
  INDEX ix_aud_fecha (fecha)
);

INSERT INTO rol (id, nombre) VALUES (1,'ADMINISTRADOR'),(2,'ORGANIZADOR'),(3,'PARTICIPANTE');
