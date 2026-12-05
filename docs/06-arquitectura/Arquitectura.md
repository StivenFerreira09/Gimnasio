# Arquitectura del sistema

Este documento describe cómo se organiza el backend del Sistema de Gestión de Gimnasio: qué componentes lo forman, cómo se comunican, cómo se protege el acceso y cómo se reparten los datos. Complementa los requerimientos (RES-13), el modelo de base de datos (sección 33) y los diagramas de secuencia del documento de UML.

## 1. Visión general

| Aspecto | Decisión |
| --- | --- |
| Estilo | Microservicios: un microservicio por dominio funcional (RES-13) |
| Tecnología del backend | Java 25 y Spring Boot 4 |
| Punto de entrada | API Gateway (Spring Cloud Gateway): el frontend web y móvil usa una sola URL |
| Ubicación de los servicios | URLs fijas: cada microservicio escucha en un puerto conocido |
| Comunicación | REST con JSON sobre HTTP, síncrona |
| Sesión | Token JWT que emite `ms-autenticacion` al iniciar sesión |
| Base de datos | Una sola base MySQL (`gimnasio`) compartida; cada microservicio escribe solo en sus tablas |
| Correo | Lo envía únicamente `ms-notificaciones` |

### 1.1. Diagrama de componentes

![Diagrama de arquitectura](/docs/assets/images/27_Diagrama_Arquitectura.png)

## 2. Componentes

| Componente | Puerto | Ruta en el gateway | Responsabilidad | Requerimientos |
| --- | --- | --- | --- | --- |
| `api-gateway` | 8080 | — | Recibe todas las peticiones del frontend, valida el token JWT y las envía al microservicio que corresponde | RF-28, RNF-02 |
| `ms-autenticacion` | 8081 | `/api/autenticacion/**` | Inicio y cierre de sesión, emisión del token, creación y recuperación de contraseña, roles, permisos, usuarios administrativos | RF-25 a RF-28, RF-37, RF-39, RF-40 |
| `ms-clientes` | 8082 | `/api/clientes/**` | Registro, consulta, búsqueda, edición y estado de clientes | RF-01 a RF-05 |
| `ms-membresias` | 8083 | `/api/membresias/**` | Tipos de membresía, beneficios, actividades incluidas, asignación, renovación y consulta de membresías | RF-06 a RF-11, RF-29, RF-30 |
| `ms-actividades` | 8084 | `/api/actividades/**` | Catálogo de actividades, espacios, programación, inscripciones y cancelaciones | RF-12 a RF-19, RF-31 a RF-33 |
| `ms-entrenadores` | 8085 | `/api/entrenadores/**` | Registro, edición, consulta, horario fijo y estado de entrenadores | RF-20 a RF-23, RF-34, RF-35 |
| `ms-panel-control` | 8086 | `/api/panel-control/**` | Indicadores del panel y configuración de los días de aviso | RF-24, RF-36 |
| `ms-notificaciones` | 8087 | No se expone | Envío de correos: enlace de creación de contraseña, código de recuperación y aviso de vencimiento | RF-41 (y el envío de RF-27 y RF-40) |

`ms-notificaciones` no tiene ruta en el gateway: solo lo llaman otros microservicios y su propia tarea diaria. RF-38 (demostración visual por perfil) corresponde al prototipo y no tiene componente en el backend.

## 3. Comunicación

### 3.1. Del frontend al backend

El frontend web y el móvil envían todas las peticiones al gateway (`http://<servidor>:8080/api/...`) con JSON. El gateway quita el prefijo de la ruta y reenvía la petición al microservicio. Por ejemplo, `GET /api/clientes/15` llega a `ms-clientes` como `GET /15`.

### 3.2. Entre microservicios

Los microservicios se llaman entre sí por HTTP, directamente, sin pasar por el gateway, usando la URL fija de cada uno (`http://localhost:8081`, etc.), configurada en el `application.properties` de quien llama. Estas son las llamadas entre servicios:

| Quién llama | A quién | Endpoint | Para qué | Cuándo |
| --- | --- | --- | --- | --- |
| `ms-clientes` / `ms-entrenadores` | `ms-autenticacion` | `POST /internal/usuarios/crear` | Crear el usuario con rol Cliente o Entrenador | Registro (RF-01, RF-20) |
| `ms-clientes` / `ms-entrenadores` | `ms-autenticacion` | `PUT /internal/usuarios/{id}` | Editar nombre, documento, correo y teléfono, que se guardan en `usuario` | Edición (RF-04, RF-21) |
| `ms-clientes` / `ms-entrenadores` | `ms-autenticacion` | `PATCH /internal/usuarios/{id}/estado` | Activar o desactivar la cuenta | Cambio de estado (RF-05, RF-35) |
| `ms-autenticacion` | `ms-notificaciones` | Por definir | Enviar el enlace de creación de contraseña o el código de recuperación | Registro de cualquier usuario (RF-40) y recuperación de contraseña (RF-27) |

Los endpoints que solo usan otros microservicios llevan el prefijo `/internal/` y el gateway no los publica. Quien llama reenvía el token JWT del usuario que hace la operación, y `ms-autenticacion` valida que ese token tenga el permiso correspondiente (por ejemplo, `CLIENTE_REGISTRAR` o `ENTRENADOR_EDITAR`).

Para **leer** datos de otro dominio no se hace una llamada HTTP: el microservicio consulta la tabla directamente en la base compartida. Por ejemplo, `ms-actividades` lee `membresia` y `tipo_membresia_actividad` para validar una inscripción (RF-15). Lo que nunca hace es **escribir** en tablas de otro dominio (sección 5).

Los flujos completos de registro, creación de contraseña, recuperación y aviso de vencimiento están en los diagramas de secuencia del documento de UML (sección 16).

## 4. Seguridad

### 4.1. Inicio de sesión y token JWT

1. El usuario envía su correo y contraseña a `POST /api/autenticacion/login` (RF-25).
2. `ms-autenticacion` valida las credenciales, que el usuario esté activo (RN-05) y que ya haya creado su contraseña (RN-56).
3. Si todo es correcto, devuelve un **token JWT firmado** que contiene el id del usuario, su rol y sus permisos.
4. El frontend guarda el token y lo envía en cada petición, en el encabezado `Authorization: Bearer <token>`.

**Contenido del token.** Lo firma `ms-autenticacion` con HS256 y la clave `JWT_SECRET`. Los demás microservicios lo validan con la misma clave y leen estos datos (claims):

| Claim | Contenido | Ejemplo |
| --- | --- | --- |
| `sub` | Id del usuario | `"3"` |
| `rol` | Nombre del rol | `"Administrador"` |
| `permisos` | Nombres de los permisos de su rol | `["CLIENTE_REGISTRAR", "..."]` |
| `correo` | Correo del usuario | `"admin@gimnasio.com"` |
| `iat` / `exp` | Fecha de emisión y de vencimiento | — |

### 4.2. Validación

- **El gateway** valida la firma y el vencimiento del token en todas las rutas, salvo las públicas. Si el token falta, es inválido o venció, responde 401 sin llegar al microservicio.
- **Cada microservicio** valida que el permiso del token autorice la operación pedida (RF-28, RNF-02), y que un Cliente o un Entrenador solo accedan a su propia información (RN-36, RN-37).
- **Rutas públicas** (sin token): iniciar sesión, solicitar y validar el código de recuperación (RF-27) y crear la contraseña desde el enlace (RF-40).

La clave con la que se firma el token se configura como variable de entorno (`JWT_SECRET`), compartida por el gateway y los microservicios. **Nunca se sube al repositorio.**

### 4.3. Consecuencias de usar JWT

El token se valida sin consultar la base de datos, así que un cambio hecho después de emitirlo no