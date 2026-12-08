# Gestión de Eventos Académicos

Proyecto Integrador Final, Temas Especiales de Programación 2 (Programación Web Avanzada),
Ingeniería en Computación, Facultad de Ingeniería, UNAM.

**Estado: alfa 0.2.** Jakarta EE funciona. Spring Boot está escrito pero **aún sin compilar ni probar**.
Auditoría de olores e informe PIF están pendientes.

Módulos: usuarios y roles, eventos, inscripciones con cupo, asistencia, panel y reportes CSV.

## Requisitos
JDK 21, Maven 3.9 o superior, Tomcat 11.0, MariaDB 12.3, HeidiSQL, Git. La primera compilación necesita
Internet para descargar dependencias; el uso normal no.

## Arranque en Windows 11
1. **Base de datos:** siga `database/README.md`.
2. **Configuración:** en PowerShell, desde la raíz: `Copy-Item config-ejemplo\config-local.example.ps1 config-local.ps1`
   y edite `config-local.ps1`.
3. **IntelliJ IDEA Community:** Open > carpeta raíz. Clic derecho en `jakarta-ee/pom.xml` > Add as Maven Project.
   En File > Project Structure seleccione el SDK 21.
4. **Ejecutar** (terminal de IntelliJ): `powershell -ExecutionPolicy Bypass -File .\scripts\desplegar-jakarta.ps1`
5. Abra http://localhost:8080/eventos
6. **Detener:** Ctrl+C en la terminal.

Community no despliega en Tomcat desde el IDE; por eso se usa el script.

## Spring Boot
Usa la misma base y el mismo `config-local.ps1` (no necesita Tomcat externo).
1. Compilar y probar: `mvn -f spring-boot/pom.xml clean package`
2. Ejecutar: `powershell -ExecutionPolicy Bypass -File scripts/ejecutar-spring.ps1`
3. Abrir http://localhost:8081/eventos
4. Pruebas de punta a punta (datos recién cargados): `python pruebas/humo.py http://localhost:8081/eventos`

Desde IntelliJ Community: abra `spring-boot/pom.xml` como proyecto Maven, ejecute `EventosApplication` y
defina en la configuración de ejecución `EVENTOS_DB_URL`, `EVENTOS_DB_USER` y `EVENTOS_DB_PASSWORD`.

## Cuentas de demostración (contraseña `Demo2026!`)
`admin@demo.local`, `organizador@demo.local`, `participante@demo.local`

## Hitos
| Etiqueta Git | Contenido |
|---|---|
| `jakarta-v0-linea-base` | G1, G4 y G7 **reproducidos a propósito**. Solo demostración local |
| `jakarta-v1-corregida` | Correcciones de G1, G4 y G7 |

Para ver v0: `git switch --detach jakarta-v0-linea-base`, cargue la base de línea base y ejecute el script
con `-LineaBase`. Para volver: `git switch main`.

## Pruebas
- Unitarias: `mvn -f jakarta-ee/pom.xml test`
- De punta a punta (aplicación en marcha, datos recién cargados, Python 3): `python pruebas\humo.py`

## Errores frecuentes
| Síntoma | Solución |
|---|---|
| `Falta la variable de entorno EVENTOS_DB_...` | Inicie con el script y revise `config-local.ps1` |
| `Access denied for user` | La contraseña no coincide con la del `CREATE USER` |
| Puerto 8080 ocupado | Detenga el otro Tomcat o servicio |
| `mvn` no se reconoce | Agregue la carpeta `bin` de Maven al PATH |

## Seguridad
Las cuentas y datos son ficticios. No use contraseñas reales ni exponga la aplicación a una red.

## Verificado y no verificado
Ver `evidencias/`. Las pruebas de esta alfa se ejecutaron en Linux con Tomcat 10.1 y MariaDB 10.11,
compilando con `javac`. **La compilación con Maven, Tomcat 11, MariaDB 12.3 y los scripts de PowerShell
aún no se han probado.**

## Autoría
Código generado con asistencia de IA (Claude, de Anthropic). El equipo debe revisarlo, probarlo y declararlo.
