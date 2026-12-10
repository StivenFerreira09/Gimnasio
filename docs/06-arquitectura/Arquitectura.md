# Arquitectura del sistema

Este documento describe cómo se organiza el Sistema de Gestión de Gimnasio: qué componentes forman el backend y el frontend, cómo se comunican, cómo se protege el acceso y cómo se reparten los datos. Complementa los requerimientos, el modelo de base de datos y los diagramas de secuencia del documento de UML.

## 1. Visión general

| Aspecto | Decisión |
| --- | --- |
| Estilo | Microservicios: un microservicio por dominio funcional |
| Tecnología del backend | Java 25 y Spring Boot 4 |
| Tecnología del frontend | React con Vite: una sola aplicación web responsive, que se adapta a computador y celular |
| Punto de entrada | API Gateway (Spring Cloud Gateway): el frontend usa una sola URL |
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
| Frontend web (`frontend/web`) | 5173 (desarrollo) | — | Pantallas de los cuatro roles; inicia sesión, guarda el token y llama al gateway | Todos los RF con interfaz |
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

El frontend es una sola aplicación web: la versión para celular es la misma, adaptada al tamaño de la pantalla (no hay una app móvil aparte). Envía todas las peticiones al gateway (`http://<servidor>:8080/api/...`) con JSON, usando un único cliente HTTP (`frontend/web/src/api/cliente.js`) que agrega el token a cada petición. El gateway quita el prefijo de la ruta y reenvía la petición al microservicio. Por ejemplo, `GET /api/clientes/15` llega a `ms-clientes` como `GET /15`. Antes de reenviarla, el gateway revisa el token (sección 4.2). Como el frontend corre en otro origen (otro puerto o dominio), el gateway lo autoriza con CORS (sección 4.4).

### 3.2. Entre microservicios

Los microservicios se llaman entre sí por HTTP, directamente, sin pasar por el gateway, usando la URL fija de cada uno (`http://localhost:8081`, etc.), configurada en el `application.properties` de quien llama. Estas son las llamadas entre servicios:

| Quién llama | A quién | Endpoint | Para qué | Cuándo |
| --- | --- | --- | --- | --- |
| `ms-clientes` / `ms-entrenadores` | `ms-autenticacion` | `POST /internal/usuarios/crear` | Crear el usuario con rol Cliente o Entrenador | Registro (RF-01, RF-20) |
| `ms-clientes` / `ms-entrenadores` | `ms-autenticacion` | `PUT /internal/usuarios/{id}` | Editar nombre, documento, correo y teléfono, que se guardan en `usuario` | Edición (RF-04, RF-21) |
| `ms-clientes` / `ms-entrenadores` | `ms-autenticacion` | `PATCH /internal/usuarios/{id}/estado` | Activar o desactivar la cuenta | Cambio de estado (RF-05, RF-35) |
| `ms-autenticacion` | `ms-notificaciones` | `POST /internal/notificaciones/enlace-contrasena` | Enviar el enlace de creación de contraseña | Registro de cualquier usuario (RF-40) |
| `ms-autenticacion` | `ms-notificaciones` | `POST /internal/notificaciones/codigo-recuperacion` | Enviar el código de recuperación | Recuperación de contraseña (RF-27) |

Los endpoints que solo usan otros microservicios llevan el prefijo `/internal/` y el gateway no los publica. Quien llama reenvía el token JWT del usuario que hace la operación, y `ms-autenticacion` valida que ese token tenga el permiso correspondiente (por ejemplo, `CLIENTE_REGISTRAR` o `ENTRENADOR_EDITAR`). Las llamadas a `ms-notificaciones` no llevan token de usuario (la recuperación de contraseña ocurre sin sesión): se protegen con la clave interna `INTERNAL_API_KEY`, que se envía en la cabecera `X-Internal-Key`.

Para **leer** datos de otro dominio no se hace una llamada HTTP: el microservicio consulta la tabla directamente en la base compartida. Por ejemplo, `ms-actividades` lee `membresia` y `tipo_membresia_actividad` para validar una inscripción (RF-15). Lo que nunca hace es **escribir** en tablas de otro dominio (sección 5).

Los flujos completos de registro, creación de contraseña, recuperación y aviso de vencimiento están en los diagramas de secuencia del documento de UML (sección 16).

## 4. Seguridad

### 4.1. Inicio de sesión y token JWT

1. El usuario envía su correo y contraseña a `POST /api/autenticacion/login` (RF-25).
2. `ms-autenticacion` valida las credenciales, que el usuario esté activo (RN-05) y que ya haya creado su contraseña (RN-56).
3. Si todo es correcto, devuelve un **token JWT firmado** que contiene el id del usuario, su rol y sus permisos.
4. El frontend guarda el token en el navegador y lo envía en cada petición, en el encabezado `Authorization: Bearer <token>`. Si el gateway responde 401 (token ausente, inválido o vencido), el frontend borra la sesión y vuelve a la pantalla de inicio de sesión.

**Dónde se guarda el token.** El frontend guarda la sesión (token, nombre, rol y permisos) en el `localStorage` del navegador, con la clave `gimnasio_sesion`, para no pedir el inicio de sesión cada vez que se recarga la página. Si alguien lograra ejecutar un script propio dentro de la página (XSS), podría leer el token. Para reducir ese riesgo:

- React escapa todo el texto que muestra, y el frontend no inserta HTML sin escapar.
- El token vence (sección 4.3), y el gateway rechaza los tokens vencidos o alterados.

La alternativa sería una cookie `httpOnly`, que el navegador envía pero ningún script puede leer. No se adoptó porque obliga a cambiar `ms-autenticacion` (emitir la cookie), el gateway (leerla en lugar del encabezado `Authorization`) y agregar protección CSRF, que hoy no se necesita porque no hay cookies.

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
- **Endpoints internos:** el gateway rechaza con 403 cualquier ruta `/api/*/internal/**`, aunque el token sea válido. Solo se llaman entre microservicios (sección 3.2).

Reglas que aplica el gateway, en este orden:

| Rutas | Regla | Respuesta si no se cumple |
| --- | --- | --- |
| `/api/*/internal/**` | Bloqueada siempre | 403 |
| `/api/autenticacion/login`, `/api/autenticacion/contrasena/**` | Pública | — |
| Todas las demás | Token válido (firma HS256 y vencimiento) | 401 |

El gateway solo valida el token: no revisa permisos. Reenvía la petición con el mismo encabezado `Authorization`, y el microservicio decide si el permiso alcanza.

La clave con la que se firma el token se configura como variable de entorno (`JWT_SECRET`), compartida por el gateway y los microservicios. **Nunca se sube al repositorio.** Lo mismo aplica a la clave interna `INTERNAL_API_KEY`.

### 4.3. Consecuencias de usar JWT

El token se valida sin consultar la base de datos, así que un cambio hecho después de emitirlo no se refleja hasta que vence:

- **Cerrar sesión (RF-26, RN-35):** el frontend borra el token.
- **Desactivar un usuario (RF-05, RF-35):** el usuario conserva el acceso hasta que su token vence.
- **Cambiar los permisos de un rol (RF-37):** los cambios aplican cuando el usuario vuelve a iniciar sesión.

Por eso el token no debe durar más de lo necesario. Su duración se configura con la variable `JWT_DURACION_MINUTOS`, sin cambiar el código. Se definió en **120 minutos**, el valor por defecto, para que el personal de recepción no tenga que iniciar sesión de nuevo en medio de la atención. Si se necesita más seguridad, basta con bajar ese valor en el `.env`.

### 4.4. CORS

El navegador solo permite que una página llame a otro origen si ese servidor lo autoriza. El frontend corre en un origen distinto al del gateway (en desarrollo, `http://localhost:5173` frente a `http://localhost:8080`), así que el gateway define qué orígenes pueden llamarlo:

| Dato | Valor |
| --- | --- |
| Orígenes permitidos | `http://localhost:5173` por defecto; se cambia con la variable `CORS_ORIGENES` (varios separados por coma) |
| Métodos | `GET`, `POST`, `PUT`, `PATCH`, `DELETE`, `OPTIONS` |
| Encabezados | `Authorization`, `Content-Type` |

La consulta previa del navegador (`OPTIONS`) se responde antes de validar el token, porque nunca lo trae. Solo el gateway configura CORS: los microservicios no reciben peticiones del navegador.

## 5. Datos

Los siete microservicios se conectan a la misma base MySQL `gimnasio`, creada con `database/schema.sql`. La regla es: **cada microservicio escribe solo en sus propias tablas**. La tabla completa de propiedad está en la sección 33 del documento de base de datos; en resumen:

| Microservicio | Tablas propias |
| --- | --- |
| `ms-autenticacion` | `usuario`, `rol`, `permiso`, `rol_permiso`, `token_contrasena` |
| `ms-clientes` | `cliente` |
| `ms-entrenadores` | `entrenador`, `horario_entrenador` |
| `ms-membresias` | `tipo_membresia`, `beneficio`, `tipo_membresia_actividad`, `tipo_membresia_beneficio`, `membresia` |
| `ms-actividades` | `actividad`, `espacio`, `programacion`, `inscripcion` |
| `ms-panel-control` | `configuracion` |
| `ms-notificaciones` | `aviso_vencimiento` |

Las filas de `cliente` y `entrenador` las crea el trigger `trg_usuario_ai` cuando `ms-autenticacion` inserta el usuario.

## 6. Tareas programadas

| Tarea | Microservicio | Frecuencia | Qué hace |
| --- | --- | --- | --- |
| Actualizar estados de membresías | `ms-membresias` | Diaria, después de medianoche | Marca como Vencida o Activa según la fecha (sección 30.3 del documento de base de datos) |
| Enviar avisos de vencimiento | `ms-notificaciones` | Diaria | Busca las membresías por avisar (consulta 8), envía el correo y registra el aviso (RF-41, RN-58) |

Ambas usan la zona horaria `America/Bogota`. El envío de avisos no depende de que la actualización de estados ya se haya ejecutado, porque la consulta 8 filtra por la fecha de vencimiento.

## 7. Estructura del código

Cada microservicio es un proyecto Maven independiente dentro de `backend/`, con la misma organización:

```
backend/ms-clientes/
├── pom.xml
└── src/main/
    ├── java/com/gimnasio/clientes/
    │   ├── controller/    endpoints REST
    │   ├── service/       reglas de negocio
    │   ├── repository/    acceso a datos (Spring Data JPA)
    │   ├── entity/        entidades JPA de sus tablas
    │   ├── dto/           objetos de entrada y salida
    │   ├── client/        llamadas HTTP a otros microservicios (si las hace)
    │   ├── config/        configuración (seguridad, JWT, etc.), si la necesita
    │   └── exception/     manejo de errores
    └── resources/application.properties
```

El gateway está en `backend/api-gateway/`. Tiene los paquetes `config/` (seguridad, validación del JWT y CORS), `dto/` y `exception/` (respuestas de error con `ApiResponse`); las rutas se definen en su `application.properties`. Ver su `README.md`.

Valores mínimos de configuración de cada microservicio (`application.properties`):

| Propiedad | Valor |
| --- | --- |
| `server.port` | El puerto de la tabla de la sección 2 |
| `spring.config.import` | `optional:file:../../.env[.properties],optional:file:.env[.properties]`, para leer el `.env` de la raíz |
| `spring.datasource.url` | `${DB_URL}` → `jdbc:mysql://localhost:3309/gimnasio` (el puerto del contenedor de la sección 34 del documento de base de datos) |
| `spring.datasource.username` / `password` | `${DB_USERNAME}` / `${DB_PASSWORD}` |
| `jwt.secret` | `${JWT_SECRET}` |

Los valores reales van en el archivo `.env` de la raíz del repositorio, que **no se sube** (está en `.gitignore`); `.env.example` muestra qué variables lleva. La base de datos se levanta con `docker compose up -d` desde la raíz.

> **En Windows:** si existe una variable de entorno del sistema con el mismo nombre (por ejemplo, `DB_USERNAME` de otro proyecto), esa variable tiene prioridad sobre el `.env`. Se revisa con `env | grep DB_` en Git Bash y se quita con `unset DB_USERNAME DB_PASSWORD` o borrándola de las variables del sistema.

### 7.1. Frontend

El frontend es un proyecto de React con Vite en `frontend/web/`:

```
frontend/web/src/
├── main.jsx            arranque: rutas y sesión
├── App.jsx             todas las rutas
├── estilos/            colores, fuentes y espacios del prototipo de Figma (variables.css)
├── api/cliente.js      axios: URL del gateway, token en cada petición, 401 → inicio de sesión
├── contexto/           sesión del usuario (AuthContext): iniciar y cerrar sesión, rol y permisos
├── rutas/              rutas protegidas por rol y pantalla inicial de cada rol
├── layout/             menú por rol (menu.js) y estructura común de las pantallas
├── componentes/        piezas reutilizables (Boton, CampoTexto)
└── paginas/            una carpeta por grupo de pantallas de los mockups
```

Cada integrante hace las pantallas de los microservicios que programó. La URL del gateway se configura con la variable `VITE_API_URL` (por defecto `http://localhost:8080/api`). El detalle de cómo ejecutarlo y cómo agregar una pantalla está en `frontend/web/README.md`.