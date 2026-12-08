# Base de datos

En HeidiSQL, conectado como `root`, abra cada archivo (Archivo > Cargar archivo SQL) y ejecútelo con F9, en este orden:

| Versión | Archivos | Base creada |
|---|---|---|
| Corregida | `schema.sql`, `data.sql` | `gestion_eventos_academicos` |
| Línea base v0 | `baseline/schema_baseline.sql`, `baseline/data_baseline.sql` | `gestion_eventos_baseline` |

Después cree el usuario de la aplicación con permisos mínimos (elija su propia contraseña):

```sql
CREATE USER 'eventos_app'@'localhost' IDENTIFIED BY 'SU_CONTRASENA_LOCAL';
GRANT SELECT, INSERT, UPDATE, DELETE ON gestion_eventos_academicos.* TO 'eventos_app'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE ON gestion_eventos_baseline.* TO 'eventos_app'@'localhost';
```

Para reiniciar los datos: `DROP DATABASE nombre_de_la_base;` y vuelva a ejecutar sus dos archivos.
`verificacion.sql` contiene las consultas de comprobación.
