# api-gateway

Punto de entrada único del backend del Sistema de Gestión de Gimnasio. Recibe todas las peticiones del frontend, valida el token JWT y las reenvía al microservicio que corresponde.

| Dato | Valor |
| --- | --- |
| Puerto | `8080` |
| Tecnología | Java 25, Spring Boot 4.2, Spring Cloud Gateway (Server Web MVC), Spring Security |
| Base de datos | No usa |
| Requerimientos | RF-28, RNF-02 |

## Cómo ejecutarlo

**Requisitos:** Java 25 y el archivo `.env` en la raíz del repositorio (copia de `.env.example` con tus valores). Para probar las rutas, los microservicios a los que reenvía deben estar corriendo.

Desde `backend/api-gateway`:

```bash
./mvnw spring-boot:run
```

Todas las peticiones del frontend (o de Postman) van al puerto `8080` con el prefijo `/api/<servicio>/`.

## Rutas

El gateway quita los dos primeros segmentos (`/api/<servicio>`) y reenvía el resto. Por ejemplo, `GET /api/autenticacion/roles` llega a `ms-autenticacion` como `GET /roles`.

| Ruta en el gateway | Microservicio | URL por defecto | Variable para cambiarla |
| --- | --- | --- | --- |
| `/api/autenticacion/**` | `ms-autenticacion` | `http://localhost:8081` | `AUTENTICACION_URL` |
| `/api/clientes/**` | `ms-clientes` | `http://localhost:8082` | `CLIENTES_URL` |
| `/api/membresias/**` | `ms-membresias` | `http://localhost:8083` | `MEMBRESIAS_URL` |
| `/api/actividades/**` | `ms-actividades` | `http://localhost:8084` | `ACTIVIDADES_URL` |
| `/api/entrenadores/**` | `ms-entrenadores` | `http://localhost:8085` | `ENTRENADORES_URL` |
| `/api/panel-control/**` | `ms-panel-control` | `http://localhost:8086` | `PANEL_CONTROL_URL` |

`ms-notificaciones` no tiene ruta: solo lo llaman otros microservicios.

## Seguridad

Las reglas se revisan en este orden:

| Rutas | Regla | Respuesta si no se cumple |
| --- | --- | --- |
| `/api/*/internal/**` | Bloqueada siempre, aunque el token sea válido | 403 |
| `/api/autenticacion/login`, `/api/autenticacion/contrasena/**` | Pública, sin token | — |
| Todas las demás | Token JWT válido: firma HS256 con `JWT_SECRET` y sin vencer | 401 |

- El gateway **solo valida el token**; no revisa permisos. Reenvía la petición con el mismo encabezado `Authorization: Bearer <token>`, y cada microservicio valida el permiso.
- Los endpoints `/internal/...` se llaman entre microservicios directamente al puerto de cada uno, sin pasar por el gateway.
- No crea tokens: los emite `ms-autenticacion` en el login.

## Respuestas de error

Los errores de seguridad se responden con el mismo formato `ApiResponse` que usan los microservicios:

```json
{
  "success": false,
  "data": null,
  "error": { "code": "TOKEN_REQUERIDO", "message": "Debe iniciar sesión para acceder a esta ruta.", "details": {} },
  "meta": { "timestamp": "...", "apiVersion": "v1.0" }
}
```

| Código | Estado | Cuándo |
| --- | --- | --- |
| `TOKEN_REQUERIDO` | 401 | La petición no trae el encabezado `Authorization` |
| `TOKEN_INVALIDO` | 401 | El token tiene una firma inválida, fue alterado o venció |
| `ACCESO_DENEGADO` | 403 | Se pidió una ruta `/internal/` con un token válido |

Estos errores ocurren en los filtros de seguridad, antes de llegar a un controlador. `ManejadorErroresSeguridad` los recibe y se los pasa a `GlobalExceptionHandler`, que arma la respuesta. Los errores propios de cada microservicio (validaciones, permisos, datos no encontrados) los responde ese microservicio y el gateway los entrega tal cual.

## Variables de entorno (`.env`)

| Variable | Obligatoria | Uso |
| --- | --- | --- |
| `JWT_SECRET` | Sí | Clave para validar el token (mínimo 32 caracteres). La misma de `ms-autenticacion` |
| `AUTENTICACION_URL`, `CLIENTES_URL`, ... | No | URL de cada microservicio, si no está en `localhost` (por ejemplo, al usar Docker) |

## Estructura

```
backend/api-gateway/
├── pom.xml
└── src/main/
    ├── java/com/gimnasio/gateway/
    │   ├── ApiGatewayApplication.java
    │   ├── config/
    │   │   ├── JwtConfig.java                   validador del token (HS256)
    │   │   ├── SeguridadConfig.java             reglas de acceso por ruta
    │   │   └── ManejadorErroresSeguridad.java   pasa los errores de seguridad al GlobalExceptionHandler
    │   ├── dto/
    │   │   └── ApiResponse.java                 formato de las respuestas
    │   └── exception/
    │       └── GlobalExceptionHandler.java      arma las respuestas de error 401 y 403
    └── resources/application.properties         puerto, .env y rutas
```

## Pruebas realizadas

Con `ms-autenticacion` en el puerto 8081 y el gateway en el 8080:

| # | Petición | Resultado |
| --- | --- | --- |
| 1 | `POST /api/autenticacion/login` sin token | 200, devuelve el token |
| 2 | `GET /api/autenticacion/roles` sin token | 401 `TOKEN_REQUERIDO` |
| 3 | `GET /api/autenticacion/roles` con token | 200 |
| 4 | `PATCH /api/autenticacion/internal/usuarios/1/estado` con token | 403 `ACCESO_DENEGADO` |
| 5 | `GET /api/autenticacion/roles` con token alterado | 401 `TOKEN_INVALIDO` |

## Problemas comunes

| Síntoma | Causa | Solución |
| --- | --- | --- |
| Falla al arrancar con `JWT_SECRET debe tener al menos 32 caracteres` | Falta el `.env` o la clave es corta | Revisar `JWT_SECRET` en el `.env` de la raíz |
| 401 `TOKEN_INVALIDO` con un token recién obtenido | El gateway y `ms-autenticacion` usan claves distintas | Usar el mismo `JWT_SECRET` en ambos |
| 500 con formato distinto a `ApiResponse` | El microservicio destino no está corriendo | Arrancarlo en su puerto |
| `000` en curl o "conexión rechazada" en Postman | El gateway no está corriendo | `./mvnw spring-boot:run` en `backend/api-gateway` |