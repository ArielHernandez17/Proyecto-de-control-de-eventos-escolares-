# Compila, copia el WAR a Tomcat y lo arranca en esta ventana (Ctrl+C para detener).
# Uso:  .\scripts\desplegar-jakarta.ps1            (versión corregida)
#       .\scripts\desplegar-jakarta.ps1 -LineaBase (solo con la etiqueta jakarta-v0-linea-base)
param([switch]$LineaBase)
$ErrorActionPreference = "Stop"
$raiz = Split-Path $PSScriptRoot -Parent
$config = Join-Path $raiz "config-local.ps1"
if (-not (Test-Path $config)) { throw "Falta config-local.ps1 (vea config-ejemplo\config-local.example.ps1)" }
. $config
if (-not (Test-Path "$env:CATALINA_HOME\bin\catalina.bat")) { throw "CATALINA_HOME no apunta a Tomcat" }
$base = if ($LineaBase) { "gestion_eventos_baseline" } else { "gestion_eventos_academicos" }
$env:EVENTOS_DB_URL = "jdbc:mariadb://$($env:EVENTOS_DB_HOST)/$base"

mvn -f "$raiz\jakarta-ee\pom.xml" clean package
if ($LASTEXITCODE -ne 0) { throw "La compilación falló" }
Remove-Item "$env:CATALINA_HOME\webapps\eventos" -Recurse -Force -ErrorAction SilentlyContinue
Copy-Item "$raiz\jakarta-ee\target\eventos.war" "$env:CATALINA_HOME\webapps\" -Force
Write-Host "Abra http://localhost:8080/eventos" -ForegroundColor Green
& "$env:CATALINA_HOME\bin\catalina.bat" run
