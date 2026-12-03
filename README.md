# EJERCICIOPRACTICO2_SANTIAGOBARRANTES

# Cine Luciérnaga: Gestión de cartelera, funciones y reservas

Caso Práctico 2. Desarrollo de Aplicaciones Web y Patrones. Universidad Fidélitas.

## Requisitos
- Java 21 o superior
- Maven (se incluye `mvnw`)
- MySQL 8.0 o superior

## Importar la base de datos
1. Abra MySQL Workbench o la consola de MySQL.
2. Ejecute el archivo `cine.sql` de la raíz del proyecto. Crea el esquema `cine` con sus tablas y datos de prueba.
3. Debe ejecutarse una sola vez sobre una instalación sin el esquema `cine`.

## Configuración
Los valores de `application.properties` son de ejemplo. Para usar sus credenciales reales hay dos opciones:
- Definir las variables de entorno `DB_USER` y `DB_PASSWORD`.
- Crear `src/main/resources/application-local.properties` (ignorado por Git) con:

```
spring.datasource.username=su_usuario
spring.datasource.password=su_clave
```

## Ejecución
```
./mvnw spring-boot:run
```
También se puede ejecutar desde el IDE. Puerto elegido: **93**. Abrir http://localhost:93

## Cuentas de prueba
| Rol | Correo | Contraseña |
|---|---|---|
| ADMIN | admin@cine.example | Cine2026! |
| USUARIO | usuario@cine.example | Cine2026! |

## Organización de paquetes
`domain`, `repository`, `service`, `serviceimpl`, `controllers`, `config`, `dto`.
Las vistas están en `src/main/resources/templates`.
