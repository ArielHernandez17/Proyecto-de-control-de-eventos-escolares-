# Gestión de Eventos Académicos

Sistema web local para administrar eventos académicos: usuarios, eventos, inscripciones, asistencia y reportes.

Proyecto Integrador Final · Temas Especiales de Programación 2 · Ingeniería en Computación · Facultad de Ingeniería, UNAM · Semestre 2027-1

**Autores:** Ariel Hernández Velázquez y Kevin Cabrera · **Profesor:** Héctor Saldaña Aldana

El mismo sistema está construido dos veces para demostrar una migración:

| Versión | Tecnologías | Dirección |
|---|---|---|
| **Spring Boot** (recomendada) | Spring MVC, Spring Security, Spring Data JPA, Thymeleaf | http://localhost:8081/eventos |
| **Jakarta EE** (original) | Servlets, JSP, JDBC, Tomcat 11 | http://localhost:8080/eventos |

Ambas usan Java 21, Maven y la misma base de datos MariaDB. Se conservan las mismas rutas, reglas de negocio y pantallas para poder comparar la migración capa por capa (`docs/migracion/migracion-por-capas.md`).

## Qué puede hacer cada usuario

| Rol | Funciones |
|---|---|
| Administrador | Todo: usuarios, eventos, inscripciones, asistencia, panel y reportes |
| Organizador | Crear y administrar **sus** eventos, ver participantes, registrar asistencia y exportar CSV |
| Participante | Ver eventos, inscribirse, cancelar y consultar su historial |

## Estado de la verificación

| Elemento | Resultado | Dónde |
|---|---|---|
| Jakarta EE: pruebas unitarias | 14 de 14 | Linux (JUnit 5) |
| Jakarta EE: pruebas de punta a punta | 67 de 67 | Linux, Tomcat 10.1, MariaDB 10.11 |
| Jakarta EE: `mvn clean package` | BUILD SUCCESS | Windows 11 |
| Spring Boot: `mvn clean test` | 10 de 10, BUILD SUCCESS | Windows 11 |
| Spring Boot: compilación y arranque | Funciona | Windows 11 |

Las dos versiones también se compilan y prueban en GitHub Actions (`.github/workflows/build.yml`). Los resultados completos están en `evidencias/` y la auditoría de código en `docs/`.

---

# Cómo iniciarlo desde cero (Windows 11)

Los comandos se escriben en **Git Bash**.

## Paso 1. Instalar los programas

| Programa | Descarga |
|---|---|
| JDK 21 | https://adoptium.net/temurin/releases/?version=21 |
| Apache Maven | https://maven.apache.org/download.cgi (agregue su carpeta `bin` al PATH) |
| MariaDB 12.3 | https://mariadb.org/download/ (**anote la contraseña de `root`**) |
| HeidiSQL | https://www.heidisql.com/download.php |
| Git | https://git-scm.com/download/win |
| IntelliJ IDEA | https://www.jetbrains.com/idea/download/ (basta la versión gratuita) |

Abra una terminal nueva y compruebe que los tres respondan:

```bash
java -version
mvn -version
git --version
```

## Paso 2. Descargar el proyecto

```bash
git clone https://github.com/ArielHernandez17/Proyecto-de-control-de-eventos-escolares-.git
cd Proyecto-de-control-de-eventos-escolares-
```

El repositorio es privado: necesita una cuenta con acceso.

## Paso 3. Crear la base de datos

1. Abra HeidiSQL y cree una sesión: servidor `127.0.0.1`, usuario `root`, puerto `3306`.
2. **Archivo > Cargar archivo SQL**, elija `database/schema.sql` (UTF-8) y pulse **F9**.
3. Haga lo mismo con `database/data.sql`.
4. Abra una consulta nueva, pegue lo siguiente y pulse **F9**. Cambie `SuClaveLocal` por una contraseña propia (solo letras y números):

```sql
CREATE USER IF NOT EXISTS 'eventos_app'@'localhost';
ALTER USER 'eventos_app'@'localhost' IDENTIFIED BY 'SuClaveLocal';
GRANT SELECT, INSERT, UPDATE, DELETE ON gestion_eventos_academicos.* TO 'eventos_app'@'localhost';
```

✅ **Comprobación:** pulse F5. Debe existir `gestion_eventos_academicos` con 7 tablas.

## Paso 4. Configurar su contraseña

```bash
cp config-ejemplo/config-local.example.ps1 config-local.ps1
notepad config-local.ps1
```

Escriba en `EVENTOS_DB_PASSWORD` la misma contraseña del paso 3 y guarde. Si MariaDB usa otro puerto, cámbielo en `EVENTOS_DB_HOST`. Este archivo nunca se sube a GitHub.

## Paso 5. Ejecutar

```bash
powershell -ExecutionPolicy Bypass -File scripts/ejecutar-spring.ps1
```

La primera vez tarda y necesita Internet para descargar bibliotecas.

✅ **Comprobación:** cuando aparezca `Started EventosApplication`, abra http://localhost:8081/eventos

Para detenerlo: **Ctrl+C**.

## Paso 6. Entrar

Todas las cuentas de demostración usan la contraseña `Demo2026!`

| Correo | Rol |
|---|---|
| `admin@demo.local` | Administrador |
| `organizador@demo.local` | Organizador |
| `participante@demo.local` | Participante |

---

# Opciones adicionales

## Abrir en IntelliJ IDEA

1. **Open** y seleccione la carpeta del proyecto.
2. **File > Project Structure > Project > SDK:** 21.
3. Clic derecho en `spring-boot/pom.xml` > **Add as Maven Project** (igual con `jakarta-ee/pom.xml`).
4. En la terminal de IntelliJ, ejecute el comando del paso 5.

Para usar el botón ▶ en `EventosApplication`, agregue en **Run > Edit Configurations > Environment variables**:

```
EVENTOS_DB_URL=jdbc:mariadb://localhost:3306/gestion_eventos_academicos;EVENTOS_DB_USER=eventos_app;EVENTOS_DB_PASSWORD=SuClaveLocal
```

## Ejecutar la versión Jakarta EE

1. Descargue el ZIP de [Tomcat 11](https://tomcat.apache.org/download-11.cgi) y descomprímalo.
2. En `config-local.ps1`, escriba esa carpeta en `CATALINA_HOME`.
3. Ejecute `powershell -ExecutionPolicy Bypass -File scripts/desplegar-jakarta.ps1`
4. Abra http://localhost:8080/eventos

## Ejecutar las pruebas

```bash
mvn -f spring-boot/pom.xml test
mvn -f jakarta-ee/pom.xml test
```

Pruebas de punta a punta (requieren [Python 3](https://www.python.org/downloads/), la aplicación en marcha y datos recién cargados, porque los modifican):

```bash
python pruebas/humo.py http://localhost:8081/eventos   # Spring Boot
python pruebas/humo.py                                 # Jakarta EE
```

Para reiniciar los datos: `DROP DATABASE gestion_eventos_academicos;` y repita los puntos 2 y 3 del paso 3.

---

# Solución de problemas

| Mensaje | Solución |
|---|---|
| `Falta config-local.ps1` | Realice el paso 4 |
| `Access denied for user 'eventos_app'` | La contraseña no coincide: repita el punto 4 del paso 3 y el paso 4 |
| `Unknown database` | Ejecute `schema.sql` y `data.sql` |
| `Connection refused` | Inicie el servicio de MariaDB y revise el puerto |
| `Port 8081 was already in use` | Detenga la otra ejecución |
| `mvn: command not found` | Agregue Maven al PATH y abra otra terminal |

---

# Información del proyecto

## Estructura

```
spring-boot/      Versión migrada
jakarta-ee/       Versión original
database/         Scripts SQL
scripts/          Arranque en Windows
config-ejemplo/   Plantilla de configuración
pruebas/          Pruebas de punta a punta
docs/             Migración y seguridad
evidencias/       Resultados de pruebas
```

## Seguridad

Contraseñas con BCrypt, autorización por rol en el servidor, protección CSRF, consultas parametrizadas y cambio del identificador de sesión al entrar. Detalle en `docs/seguridad/G1-G4-G7.md`.

La etiqueta `jakarta-v0-linea-base` contiene fallas **introducidas a propósito** (G1, G4 y G7) para compararlas con `jakarta-v1-corregida`. Úsela solo en local; requiere los scripts de `database/baseline/`.

## Mejoras futuras

- Convertir los estados de eventos e inscripciones (hoy constantes de texto) en tipos enumerados.
- Limitar los intentos fallidos de inicio de sesión.
- Validar el esquema contra las entidades al arrancar (`spring.jpa.hibernate.ddl-auto=validate`).
- Sustituir el valor `0` como "todos" en los filtros por un valor opcional.

## Autoría

Código generado con asistencia de inteligencia artificial (Claude, de Anthropic). El equipo es responsable de revisarlo, probarlo y declararlo.
