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

## CORS

El frontend (React con Vite) corre en otro origen (`http://localhost:5173`), y el navegador bloquea sus peticiones al gateway si este no lo autoriza. `CorsConfig` define qué orígenes pueden llamar a `/api/**`:

| Dato | Valor |
| --- | --- |
| Orígenes permitidos | `http://localhost:5173` por defecto; se cambia con la variable `CORS_ORIGENES` (varios separados por coma) |
| Métodos | `GET`, `POST`, `PUT`, `PATCH`, `DELETE`, `OPTIONS` |
| Encabezados | `Authorization`, `Content-Type` |

La consulta previa del navegador (`OPTIONS`) se responde antes de validar el token, porque nunca lo trae. Un origen que no está en la lista recibe 403. Solo el gateway configura CORS: los microservicios no reciben peticiones del navegador.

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
| `CORS_ORIGENES` | No | Orígenes del frontend que pueden llamar al gateway. Por defecto `http://localhost:5173` |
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
    │   │   ├── CorsConfig.java                  orígenes del frontend permitidos (CORS)
    │   │   └── ManejadorErroresSeguridad.java   pasa los errores de seguridad al GlobalExceptionHandler
    │   ├── dto/
    │   │   └── ApiResponse.java                 formato de las respuestas
    │   └── exception/
    │       └── GlobalExceptionHandler.java      arma las respuestas de error 401 y 403
    └── resources/application.properties         puerto, .env y rutas
```

## Pruebas automáticas

`GatewaySeguridadTest` levanta el gateway en un puerto al azar y, en lugar de los microservicios, un servidor HTTP falso. No necesita MySQL ni los demás servicios:

```bash
./mvnw test -Dtest=GatewaySeguridadTest
```

| Prueba | Qué comprueba |
| --- | --- |
| Rutas públicas | `login` y `contrasena/**` pasan sin token y llegan sin el prefijo (`/api/autenticacion/login` → `/login`) |
| Sin token | 401 `TOKEN_REQUERIDO`; la petición no llega al servicio |
| Token con otra clave o vencido | 401 `TOKEN_INVALIDO` |
| Token válido | Llega al servicio con el mismo encabezado `Authorization` |
| `/internal/**` | 403 `ACCESO_DENEGADO` aunque el token sea válido |
| CORS | La consulta previa desde `http://localhost:5173` se permite; desde otro origen, 403 |

## Pruebas manuales

Con `ms-autenticacion` en el puerto 8081 y el gateway en el 8080:

| # | Petición | Resultado |
| --- | --- | --- |
| 1 | `POST /api/autenticacion/login` sin token | 200, devuelve el token |
| 2 | `GET /api/autenticacion/roles` sin token | 401 `TOKEN_REQUERIDO` |
| 3 | `GET /api/autenticacion/roles` con token | 200 |
| 4 | `PATCH /api/autenticacion/internal/usuarios/1/estado` con token | 403 `ACCESO_DENEGADO` |
| 5 | `GET /api/autenticacion/roles` con token alterado | 401 `TOKEN_INVALIDO` |
| 6 | `OPTIONS /api/autenticacion/login` con `Origin: http://localhost:5173` | 200 con `Access-Control-Allow-Origin` |
| 7 | `OPTIONS /api/autenticacion/login` con un origen no permitido | 403 |
| 8 | `GET /api/autenticacion/roles` sin token, con `Origin: http://localhost:5173` | 401 `TOKEN_REQUERIDO` con `Access-Control-Allow-Origin` |

## Problemas comunes

| Síntoma | Causa | Solución |
| --- | --- | --- |
| Falla al arrancar con `JWT_SECRET debe tener al menos 32 caracteres` | Falta el `.env` o la clave es corta | Revisar `JWT_SECRET` en el `.env` de la raíz |
| 401 `TOKEN_INVALIDO` con un token recién obtenido | El gateway y `ms-autenticacion` usan claves distintas | Usar el mismo `JWT_SECRET` en ambos |
| 500 con formato distinto a `ApiResponse` | El microservicio destino no está corriendo | Arrancarlo en su puerto |
| `000` en curl o "conexión rechazada" en Postman | El gateway no está corriendo | `./mvnw spring-boot:run` en `backend/api-gateway` |
| En el navegador: `blocked by CORS policy` | El origen del frontend no está permitido | Agregarlo en `CORS_ORIGENES` del `.env` y reiniciar el gateway |