# Frontend web

Interfaz web del Sistema de Gestión de Gimnasio (Gymrat), hecha con React y Vite. Es una sola aplicación responsive: en computador muestra un menú lateral fijo, y en celular se adapta con menú desplegable (Administrador y Recepcionista) o barra inferior (Cliente y Entrenador).

| Dato | Valor |
| --- | --- |
| Puerto (desarrollo) | `5173` |
| Tecnología | React, Vite, React Router, axios |
| Diseño | Prototipo web en Figma (tema oscuro, fuentes Poppins y Work Sans) |
| Backend | Todas las peticiones van al API Gateway (`http://localhost:8080/api`) |

## Cómo ejecutarlo

**Requisitos:** Node.js 22 o superior. Para iniciar sesión, deben estar corriendo MySQL, `ms-autenticacion` y el `api-gateway`.

Desde `frontend/web`:

```bash
npm install        # solo la primera vez, o cuando cambie package.json
npm run dev
```

Abre http://localhost:5173.

Si el gateway no está en `http://localhost:8080`, crea un archivo `.env` en `frontend/web` (copia de `.env.example`) con la variable `VITE_API_URL`.

## Estructura

```
src/
├── main.jsx                 arranque: rutas y sesión
├── App.jsx                  todas las rutas
├── estilos/
│   ├── variables.css        colores, fuentes y espacios del Figma (página "00 · Fundamentos")
│   └── global.css           estilos generales
├── api/
│   └── cliente.js           axios: URL del gateway, token en cada petición, 401 → login
├── contexto/
│   └── AuthContext.jsx      sesión: iniciarSesion, cerrarSesion, tienePermiso
├── rutas/
│   ├── RutaProtegida.jsx    exige sesión y, si se indica, un rol permitido
│   └── rutaInicial.js       pantalla inicial de cada rol
├── layout/
│   ├── menu.js              opciones del menú y roles que las ven
│   └── MainLayout.jsx       menú lateral, encabezado y barra inferior
├── ├── componentes/             piezas reutilizables (Boton, CampoTexto, CampoCodigo, Aviso, Logo, Insignia, Modal)
├── assets/                  imágenes e íconos descargados de Figma
└── paginas/
    ├── acceso/              A. Login y recuperación de contraseña (panel con foto: AccesoLayout)
    ├── usuarios/            G. Usuarios, roles y permisos (permisos.js: textos y grupos de cada permiso)
    └── general/             EnConstruccion: pantalla provisional
```

## Cómo agregar una pantalla

1. Crea la pantalla en `src/paginas/<grupo>/`, por ejemplo `src/paginas/clientes/Clientes.jsx`.
2. Llama al backend con el cliente compartido; el token y la URL ya van incluidos:
   ```js
   import cliente, { obtenerMensajeError } from '../../api/cliente.js'

   const respuesta = await cliente.get('/clientes')
   const lista = respuesta.data.data // ApiResponse: los datos van dentro de "data"
   ```
3. En `src/App.jsx`, agrega la pantalla en `PANTALLAS`:
   ```js
   const PANTALLAS = {
     '/clientes': <Clientes />,
   }
   ```
4. Si es una opción nueva del menú, agrégala también en `src/layout/menu.js` con los roles que la pueden ver.

| Grupo de pantallas | Carpeta | Responsable |
| --- | --- | --- |
| A. Acceso · G. Usuarios, roles, permisos y configuración | `acceso/`, `usuarios/` | Ana Martinez |
| C. Clientes · F. Entrenadores | `clientes/`, `entrenadores/` | Stiven Ferreira |
| E. Actividades, espacios y programación · B. Inicio y panel | `actividades/`, `panel/` | Sergio David |
| D. Membresías y beneficios | `membresias/` | Julian Rosas |
| H. Vistas del cliente · I. Vistas del entrenador | `cliente/`, `entrenador/` | Por repartir |
| H1. Mi información (cliente) | `cliente/` | Ana Martinez |
| H2 a H8. Vistas del cliente · I. Vistas del entrenador | `cliente/`, `entrenador/` | Por repartir |

## Componentes comunes

| Componente | Uso | Propiedades |
| --- | --- | --- |
| `Boton` | Botones de acción | `variante`: `primario` (verde, por defecto), `secundario` o `peligro`; además las de un `<button>` (`type`, `onClick`, `disabled`...) |
| `CampoTexto` | Campo de formulario con etiqueta | `id`, `etiqueta`, `error` (texto en rojo debajo); además las de un `<input>` (`type`, `value`, `onChange`, `required`...) |
| `CampoCodigo` | Código de varios dígitos, una casilla por dígito | `valor`, `alCambiar`, `conError`, `longitud` (6 por defecto) |
| `Aviso` | Mensaje de éxito, error o información | `tipo`: `exito`, `error` o `info`; `alCerrar` (muestra la ✕); `className` |
| `Logo` | Logo de Gymrat con el ícono de la pesa | — |
| `Insignia` | Etiqueta de color para un rol o un estado | `tipo`: `primario`, `exito`, `info`, `alerta`, `peligro` o `neutro` |
| `Modal` | Ventana sobre la pantalla; se cierra con Esc o tocando el fondo | `titulo`, `alCerrar`; los botones van dentro de `<div className="modal-acciones">` |
| `Icono` | Ícono SVG del menú y de las acciones; toma el color del texto | `nombre` (ver, inicio, clientes, membresias, beneficios, actividades, espacios, programacion, persona, roles, configuracion, inscripciones, horario, salir), `tamano` (16 por defecto) |

```jsx
<CampoTexto id="correo" etiqueta="Correo" type="email" value={correo} onChange={(e) => setCorreo(e.target.value)} />
<Boton type="submit">Guardar</Boton>
<Boton variante="peligro" onClick={desactivar}>Desactivar</Boton>
<Aviso tipo="exito" alCerrar={() => setMensaje('')}>Cliente registrado.</Aviso>
```

## Reglas

- Los colores, fuentes y espacios se toman de `estilos/variables.css`; no se escriben códigos de color en las pantallas. Si en Figma cambia un color, se cambia solo en ese archivo.
- Ocultar un botón con `tienePermiso(...)` mejora la experiencia, pero la seguridad la hace siempre el backend.
- El corte entre celular y computador es `768px` en todos los `.css`.
- Los mensajes de error se muestran con `obtenerMensajeError(error)`, que toma el texto que envía el backend en `ApiResponse`. Para decidir qué hacer según el error están `obtenerCodigoError(error)` (por ejemplo `"CODIGO_INCORRECTO"`) y `obtenerDetallesError(error)` (errores por campo).

## Pendiente

- Igualar con Figma el menú: íconos en cada opción y tarjeta del usuario abajo.
- El código de recuperación todavía no llega al correo: falta la integración con `ms-notificaciones`.