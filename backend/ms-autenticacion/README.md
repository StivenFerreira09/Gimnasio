# ms-autenticacion

Microservicio de autenticación del Sistema de Gestión de Gimnasio. Se encarga del inicio de sesión con JWT, la creación y recuperación de contraseñas, los roles y permisos, los usuarios administrativos y las cuentas de clientes y entrenadores que piden los otros microservicios.

| Dato | Valor |
| --- | --- |
| Puerto | `8081` |
| Ruta en el gateway | `/api/autenticacion/**` |
| Tecnología | Java 25, Spring Boot 4.2, Spring Security, Spring Data JPA |
| Tablas propias | `usuario`, `rol`, `permiso`, `rol_permiso`, `token_contrasena` |
| Requerimientos | RF-25 a RF-28, RF-37, RF-39, RF-40 · RES-11 |

## Cómo ejecutarlo

**Requisitos:** Java 25, Docker Desktop y el archivo `.env` en la raíz del repositorio (copia de `.env.example` con tus valores).

1. Desde la raíz del repositorio, levanta la base de datos:

   ```bash
   docker compose up -d
   ```

2. Desde `backend/ms-autenticacion`, arranca el servicio:

   ```bash
   ./mvnw spring-boot:run
   ```

3. Abre la documentación y pruebas de la API en **http://localhost:8081/swagger-ui.html**.

Al arrancar, Hibernate valida que las entidades coincidan con las tablas (`ddl-auto=validate`), y si no existe ningún Administrador, el servicio lo crea con los datos `ADMIN_*` del `.env` (RES-11).

## Variables de entorno (`.env`)

| Variable | Obligatoria | Uso |
| --- | --- | --- |
| `DB_URL` | Sí | URL de MySQL, por ejemplo `jdbc:mysql://localhost:3309/gimnasio` |
| `DB_USERNAME` / `DB_PASSWORD` | Sí | Usuario y contraseña de MySQL |
| `JWT_SECRET` | Sí | Clave para firmar el token (mínimo 32 caracteres). Debe ser la misma en todos los microservicios |
| `JWT_DURACION_MINUTOS` | No | Duración del token; por defecto 120 |
| `ADMIN_CORREO`, `ADMIN_CONTRASENA`, `ADMIN_DOCUMENTO` | Para crear el primer Administrador | Datos de la primera cuenta Administrador |
| `ADMIN_NOMBRE` | No | Por defecto, "Administrador inicial" |
| `INTERNAL_API_KEY` | Para enviar correos | Clave interna de ms-notificaciones (cabecera `X-Internal-Key`). Debe ser la misma en los dos servicios |
| `NOTIFICACIONES_URL` | No | Dirección de ms-notificaciones; por defecto `http://localhost:8087` |
| `FRONTEND_URL` | No | Dirección del frontend para armar el enlace del correo; por defecto `http://localhost:5173` |

## Endpoints

Las rutas son las del microservicio. Desde el frontend, a través del gateway, llevan delante `/api/autenticacion` (por ejemplo, `POST /api/autenticacion/login`).

### Públicos (sin token)

| Método y ruta | Qué hace | Requerimiento |
| --- | --- | --- |
| `POST /login` | Valida correo y contraseña y devuelve el token JWT con el rol y los permisos | RF-25 |
| `POST /contrasena/crear` | Crea la contraseña con el token del enlace del correo (24 horas, un solo uso) | RF-40 |
| `POST /contrasena/recuperar/solicitar` | Genera el código de recuperación (15 minutos) y lo envía al correo | RF-27 |
| `POST /contrasena/recuperar/verificar` | Verifica el código sin cambiar la contraseña; si es incorrecto, cuenta como intento | RF-27 |
| `POST /contrasena/recuperar/restablecer` | Cambia la contraseña con el código (máximo 3 intentos) | RF-27 |

Cerrar sesión (RF-26) no tiene endpoint: el frontend borra el token.

### Para el frontend (token y permiso)

| Método y ruta | Permiso | Qué hace | Requerimiento |
| --- | --- | --- | --- |
| `GET /usuarios` | `ROL_PERMISO_ADMINISTRAR` | Lista todos los usuarios ordenados por nombre | RF-37 |
| `GET /usuarios/{id}` | `ROL_PERMISO_ADMINISTRAR` | Consulta los datos de un usuario | RF-37 |
| `POST /usuarios/administrativos` | `USUARIO_ADMINISTRATIVO_REGISTRAR` | Registra un Administrador o Recepcionista | RF-39 |
| `GET /roles` | `ROL_PERMISO_ADMINISTRAR` | Lista los roles con sus permisos | RF-37 |
| `GET /permisos` | `ROL_PERMISO_ADMINISTRAR` | Lista todos los permisos | RF-37 |
| `PUT /roles/{id}/permisos` | `ROL_PERMISO_ADMINISTRAR` | Reemplaza los permisos de un rol | RF-37 |
| `PUT /usuarios/{id}/rol` | `ROL_PERMISO_ADMINISTRAR` | Cambia el rol de un usuario | RF-37 |

Reglas de RF-37: los permisos `ROL_PERMISO_ADMINISTRAR` y `USUARIO_ADMINISTRATIVO_REGISTRAR` son exclusivos del Administrador (no se le quitan ni se asignan a otro rol), y nadie puede cambiar su propio rol.

### Internos (los llaman ms-clientes y ms-entrenadores)

Exigen el token del usuario que hace la operación; el permiso depende del rol del usuario afectado.

| Método y ruta | Permiso (Cliente / Entrenador) | Qué hace |
| --- | --- | --- |
| `POST /internal/usuarios/crear` | `CLIENTE_REGISTRAR` / `ENTRENADOR_REGISTRAR` | Crea la cuenta sin contraseña y envía su enlace de creación. Solo roles Cliente y Entrenador |
| `PUT /internal/usuarios/{id}` | `CLIENTE_EDITAR` / `ENTRENADOR_EDITAR` | Edita nombre, documento, correo y teléfono |
| `PATCH /internal/usuarios/{id}/estado` | `CLIENTE_CAMBIAR_ESTADO` / `ENTRENADOR_CAMBIAR_ESTADO` | Activa o desactiva la cuenta |

## Formato de las respuestas

Todas las respuestas usan `ApiResponse`:

```json
{
  "success": true,
  "data": { },
  "error": null,
  "meta": { "timestamp": "2026-12-04T12:00:00Z", "apiVersion": "v1.0" }
}
```

Cuando hay un error, `success` es `false`, `data` es `null` y `error` trae `code`, `message` y `details` (campo con su mensaje).

| Código HTTP | `error.code` | Cuándo |
| --- | --- | --- |
| 400 | `DATOS_INVALIDOS` | Un campo no cumple sus validaciones |
| 400 | `JSON_INVALIDO` / `PARAMETRO_INVALIDO` | El cuerpo o un dato de la ruta no tienen el formato esperado |
| 400 | `ROL_NO_PERMITIDO` | El rol no está permitido en esa operación |
| 400 | `CONTRASENAS_NO_COINCIDEN` | La contraseña y su confirmación son distintas (RN-57) |
| 400 | `ENLACE_INVALIDO` | El enlace no existe, ya se usó o venció |
| 400 | `CODIGO_INCORRECTO` / `CODIGO_INVALIDO` | El código no coincide, o no hay uno vigente (RN-53) |
| 400 | `PERMISO_EXCLUSIVO` / `CAMBIO_ROL_PROPIO` | Reglas de roles y permisos |
| 401 | `CREDENCIALES_INVALIDAS` | Correo o contraseña incorrectos |
| 401 | `TOKEN_REQUERIDO` | La petición no trae token |
| 401 | `TOKEN_INVALIDO` | El token es inválido, fue alterado o venció |
| 403 | `ACCESO_DENEGADO` / `USUARIO_INACTIVO` | Sin el permiso necesario, o cuenta inactiva (RN-05) |
| 404 | `USUARIO_NO_ENCONTRADO` / `RECURSO_NO_ENCONTRADO` / `IDENTIDAD_NO_VERIFICADA` / `RUTA_NO_ENCONTRADA` | No existe lo buscado |
| 405 | `METODO_NO_PERMITIDO` | Método HTTP equivocado |
| 409 | `DATO_DUPLICADO` / `CONFLICTO_DE_DATOS` | Correo o documento ya registrado, o la base rechazó el cambio |
| 503 | `CORREO_NO_ENVIADO` | ms-notificaciones no pudo enviar el enlace o el código; no se guarda nada (la causa queda en la consola) |
| 500 | `ERROR_INTERNO` | Error inesperado (el detalle queda en la consola) |

## Estructura

```
src/main/java/com/gimnasio/autenticacion/
├── client/        NotificacionesClient (llama a ms-notificaciones)
├── config/        PasswordConfig, JwtConfig, SeguridadConfig, ManejadorErroresSeguridad, OpenApiConfig, AdministradorInicial
├── controller/    AuthController, ContrasenaController, UsuarioController, UsuarioInternoController, RolController
├── service/       AuthService, JwtService, ContrasenaService, UsuarioService, RolService, TokenService, PermisoValidador
├── repository/    UsuarioRepository, RolRepository, PermisoRepository, TokenContrasenaRepository
├── entity/        Usuario, Rol, Permiso, TokenContrasena y sus enums
├── dto/           ...Request, ...Response y ApiResponse
└── exception/     excepciones propias y GlobalExceptionHandler
```

## Probar en Swagger

1. `POST /login` con el correo y la contraseña del Administrador del `.env` → copia el `token`.
2. Botón **Authorize** → pega el token → **Authorize**.
3. Prueba los demás endpoints. El token dura 2 horas; al vencer, repite el login.

## Envío de correos

Los correos los envía `ms-notificaciones` (`NotificacionesClient`, por `/internal/notificaciones` con la cabecera `X-Internal-Key`):

- **Enlace para crear la contraseña (RF-40):** al registrar un usuario. El enlace apunta a la pantalla del frontend `/crear-contrasena?token=<token>` (por ejemplo, `http://localhost:5173/crear-contrasena?token=...` en local).
- **Código de recuperación (RF-27):** al solicitarlo en `/contrasena/recuperar/solicitar`.

Si el correo no se puede enviar, la operación se deshace y responde `503 CORREO_NO_ENVIADO`. Para probar, ms-notificaciones debe estar encendido con la misma `INTERNAL_API_KEY` y una cuenta de correo configurada.

## Pruebas automáticas

Pruebas unitarias de los servicios con Mockito. No necesitan MySQL ni ms-notificaciones:

```bash
./mvnw test -Dtest='*ServiceTest'
```

| Clase | Qué comprueba |
| --- | --- |
| `AuthServiceTest` | Login correcto (token con rol, permisos y 120 minutos), credenciales inválidas, usuario sin contraseña e inactivo, token rechazado con otra clave |
| `ContrasenaServiceTest` | Crear contraseña desde el enlace (vencido, usado, confirmación distinta) y recuperación: código nuevo, intentos, vencimiento, restablecer |
| `UsuarioServiceTest` | Registro sin contraseña, enlace al frontend con su hash guardado, datos duplicados, roles permitidos por cada vía, permiso según el rol y correo no enviado |
| `RolServiceTest` | Permisos exclusivos del Administrador, permisos repetidos o inexistentes y cambio de rol propio |
| `TokenServiceTest` | Formato del token del enlace, hash SHA-256 y código de 6 dígitos |

`./mvnw test` corre además `MsAutenticacionApplicationTests`, que sí necesita MySQL encendido.

## Problemas comunes

| Síntoma | Causa | Solución |
| --- | --- | --- |
| `Connection refused` al arrancar | MySQL está apagado | Abrir Docker Desktop y ejecutar `docker compose up -d` en la raíz |
| `Access denied for user '...'` con un usuario de otro proyecto | Una variable de Windows con el mismo nombre pisa el `.env` | `env \| grep DB_` en Git Bash y borrar la variable del sistema (o `unset DB_USERNAME DB_PASSWORD`) |
| 401 en Swagger aunque hiciste login | El token no está en **Authorize** o venció | Repetir el login y autorizar de nuevo |
| `Failed to delete ... target` al compilar | OneDrive bloquea la carpeta | `rm -rf target` y volver a compilar |
| `503 CORREO_NO_ENVIADO` al registrar o pedir el código | ms-notificaciones está apagado, la `INTERNAL_API_KEY` no coincide o falta la cuenta de correo | Revisar la consola de ms-autenticacion (ahí queda la causa) y encender o configurar ms-notificaciones |