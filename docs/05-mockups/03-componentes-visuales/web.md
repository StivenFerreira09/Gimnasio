# Componentes visuales web

Este documento describe las reglas visuales compartidas por las pantallas web de Gymrat. Los valores de color, tipografía y espacios se centralizan en frontend/web/src/estilos/variables.css.

## Identidad y tema

La interfaz usa tema oscuro por defecto y conserva un tema claro. Los componentes deben consumir variables CSS para adaptarse a ambos temas.

| Uso | Variable |
|---|---|
| Verde de marca y acción principal | --color-primario |
| Texto verde con contraste en ambos temas | --color-primario-claro |
| Fondo general | --color-fondo |
| Tarjetas y superficies | --color-superficie |
| Menú lateral | --color-menu |
| Texto principal y secundario | --color-texto, --color-texto-suave |
| Bordes | --color-borde, --color-borde-fuerte |
| Éxito, alerta, peligro e información | --color-exito, --color-alerta, --color-peligro, --color-enlace |
| Fuente de títulos y de contenido | --fuente-titulos, --fuente |
| Espaciado y radio | --espacio-1 a --espacio-5, --radio |

No se escriben códigos de color en las pantallas. Si cambia la identidad visual en Figma, se actualiza variables.css.

## Tipografía y jerarquía

- Los títulos usan Poppins; el contenido, Work Sans.
- El título de pantalla debe distinguirse del título de tarjeta o sección.
- Los datos de resumen usan una cifra grande y tabular para que los valores se comparen con rapidez.
- Etiquetas, ayudas y mensajes secundarios conservan contraste suficiente con el fondo.

## Estructura de pantalla

- Las vistas protegidas usan MainLayout.jsx, el menú definido en layout/menu.js y el espacio de contenido compartido.
- Cada página tiene un encabezado con título y una descripción breve. La acción principal aparece al lado derecho en escritorio y debajo del encabezado en móvil.
- Listados y formularios se agrupan en superficies con borde y fondo de tarjeta.
- La interfaz se adapta desde el corte común de 768 px. En celular, las tablas se convierten en tarjetas y los formularios pasan a una sola columna.
- Se mantiene el tema seleccionado con las variables CSS; no se fuerza una paleta distinta en cada página.

## Componentes reutilizables

| Componente | Uso |
|---|---|
| Boton | Acciones principales, secundarias y destructivas (primario, secundario, peligro). |
| CampoTexto | Campo de texto con etiqueta visible y mensaje de validación asociado. |
| Modal | Formularios breves, confirmaciones y detalles. Se cierra con Escape o tocando el fondo. |
| Aviso | Mensajes de éxito, error o información; los errores se anuncian como alerta. |
| Insignia | Estados y categorías con texto además del color. |
| Icono | Iconos del menú y acciones, usando los nombres admitidos por el componente. |

Los botones usan verbos concretos, muestran su estado de carga y se deshabilitan mientras se guarda. Las acciones destructivas solicitan confirmación.

## Estados de datos

Cada consulta debe mostrar un estado de carga. Si la API responde sin registros, se explica el estado vacío y se ofrece la acción principal cuando corresponda. Si ocurre un error, se muestra el mensaje con obtenerMensajeError(error) y una opción para reintentar cuando la consulta pueda repetirse.

Las pantallas leen el cuerpo de respuesta de ApiResponse desde respuesta.data.data. Para errores por campo pueden usarse obtenerCodigoError(error) y obtenerDetallesError(error). El cliente Axios de src/api/cliente.js agrega automáticamente la URL del gateway y el token JWT.

## Pantallas de actividades y panel

### Inicio y panel

src/paginas/panel/Inicio.jsx atiende /inicio.

- Administrador: consulta /panel-control/indicadores y presenta clientes activos, membresías activas, vencidas, próximas a vencer y actividades programadas. La fecha de corte y los días de aviso se muestran como contexto.
- Las tarjetas usan el componente Icono para representar clientes, membresías y actividades; sus títulos y horas usan el color de texto verde para conservar contraste en tema claro y oscuro. Inicio importa Actividades.css porque reutiliza sus clases gestion-*.
- Recepcionista: muestra accesos a tareas de atención y las actividades de hoy consultadas en /actividades/programaciones.
- El panel de indicadores requiere DASHBOARD_CONSULTAR; la autorización final siempre corresponde al backend.

### Catálogo de actividades

src/paginas/actividades/Actividades.jsx atiende /actividades y consume:

- GET /actividades/catalogo
- POST /actividades/catalogo
- PUT /actividades/catalogo/{id}
- PATCH /actividades/catalogo/{id}/estado

El formulario solicita nombre, descripción y capacidad máxima. El catálogo presenta estado, búsqueda y acciones para editar, activar o desactivar. Desactivar no elimina las asociaciones ni las programaciones existentes.

### Espacios

src/paginas/actividades/Espacios.jsx atiende /espacios y consume GET, POST y PUT en /actividades/espacios. El formulario solicita nombre y capacidad. Los espacios registrados quedan disponibles para crear programaciones.

### Programación semanal

src/paginas/actividades/Programacion.jsx atiende /programacion y consume GET /actividades/programaciones. El Administrador puede crear una programación con actividad, día, hora de inicio y fin, espacio y entrenador. El backend valida cruces de horario, el estado del entrenador y su horario fijo.

Administrador y Recepcionista pueden consultar inscritos mediante GET /actividades/programaciones/{id}/inscritos. El Administrador puede cancelar una programación mediante PATCH /actividades/programaciones/{id}/cancelar; la confirmación explica que también se cancelan las inscripciones activas.

El Administrador con permiso PROGRAMACION_ASIGNAR_ENTRENADOR puede cambiar el entrenador mediante PATCH /actividades/programaciones/{id}/entrenador enviando { idEntrenador }. La pantalla solo ofrece entrenadores activos y actualiza la agenda después de guardar.

## Accesibilidad e interacción

- Cada control de formulario tiene etiqueta visible y está asociado con su campo.
- El foco de teclado conserva un contorno visible; los modales reciben el foco al abrirse y se cierran con Escape.
- Los estados siempre incluyen texto, no solo color.
- Las acciones no disponibles se deshabilitan y las confirmaciones aclaran su efecto.
- En tamaños pequeños, las acciones mantienen un área cómoda de interacción y no producen desplazamiento horizontal de toda la página.
