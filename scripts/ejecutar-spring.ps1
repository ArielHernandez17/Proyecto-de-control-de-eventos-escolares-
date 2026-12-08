# Arranca la versión Spring Boot en http://localhost:8081/eventos  (Ctrl+C para detener).
$ErrorActionPreference = "Stop"
$raiz = Split-Path $PSScriptRoot -Parent
$config = Join-Path $raiz "config-local.ps1"
if (-not (Test-Path $config)) { throw "Falta config-local.ps1 (vea config-ejemplo\config-local.example.ps1)" }
. $config
$env:EVENTOS_DB_URL = "jdbc:mariadb://$($env:EVENTOS_DB_HOST)/gestion_eventos_academicos"
mvn -f "$raiz\spring-boot\pom.xml" spring-boot:run
