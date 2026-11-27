# Sistema de Gestión para Gimnasios

Plataforma diseñada para optimizar y centralizar la gestión operativa y administrativa de un gimnasio. El sistema facilita el control de clientes, membresías, actividades y entrenadores, reduce la dependencia de registros manuales y mejora el acceso a la información.

---

## Objetivo del proyecto

Desarrollar una solución centralizada que mejore la organización y la administración de un gimnasio, orientada a:

* **Optimizar la administración:** mantener un control claro y actualizado de los clientes, sus membresías y las fechas de vencimiento.
* **Centralizar la información:** reunir en una sola plataforma la información de clientes, membresías, actividades, entrenadores y otros procesos administrativos.
* **Mejorar la gestión operativa:** facilitar el registro, la consulta y la actualización de la información necesaria para el funcionamiento diario del gimnasio.
* **Fortalecer la gestión de actividades:** facilitar la programación de actividades, la asignación de entrenadores y la gestión de inscripciones.
* **Reducir procesos manuales:** disminuir el uso de registros dispersos y hojas de cálculo.

---

## Arquitectura

El backend se desarrolla con **Spring Boot** bajo una arquitectura de **microservicios**. Cada módulo funcional del sistema es un microservicio independiente. La información se almacena en **MySQL** (RES-03).

| Microservicio | Responsabilidad | Requerimientos |
| --- | --- | --- |
| `ms-clientes` | Registro, consulta, búsqueda, edición y cambio de estado de clientes. | RF-01 a RF-05 |
| `ms-membresias` | Tipos de membresía, beneficios, actividades incluidas con sus límites, asignación, renovación y consulta de membresías. | RF-06 a RF-11, RF-29, RF-30 |
| `ms-actividades` | Catálogo de actividades, espacios, programación, inscripciones y cancelaciones. | RF-12 a RF-19, RF-31 a RF-33 |
| `ms-entrenadores` | Registro, edición, consulta, horario fijo y cambio de estado de entrenadores. | RF-20 a RF-23, RF-34, RF-35 |
| `ms-panel-control` | Panel con indicadores generales y configuración de los días de aviso de vencimiento. | RF-24, RF-36 |
| `ms-autenticacion` | Inicio y cierre de sesión, recuperación de contraseña, roles, permisos y registro de usuarios administrativos. | RF-25 a RF-28, RF-37, RF-39 |
| `ms-notificaciones` | Envío de correos: enlace para crear la contraseña, código de recuperación de contraseña y aviso de vencimiento de membresía al cliente. | RF-27 (envío del código) |

---

## Alcance del sistema

### Gestión de clientes

Registro de clientes con sus datos personales, consulta, búsqueda, edición y activación o desactivación. Un cliente inactivo no puede iniciar sesión.

### Gestión de membresías

Creación de tipos de membresía con precio y duración, configuración de las actividades que incluye cada tipo (con su límite de inscripciones) y de los beneficios informativos. Asignación y renovación de membresías con cálculo automático de la fecha de vencimiento.

### Gestión de actividades

Catálogo de actividades y espacios del gimnasio, programación de actividades por día y horario con su espacio y entrenador, inscripción y cancelación por parte de los clientes, y consulta de inscritos.

### Gestión de entrenadores

Registro y consulta de entrenadores, definición de su horario fijo y asignación a las actividades programadas.

### Panel de control

Visión general de la operación: clientes activos, membresías activas y vencidas, membresías próximas a vencer (según los días de aviso que configura el administrador) y actividades programadas.

### Autenticación y permisos

Acceso al sistema mediante correo electrónico y contraseña, con cuatro roles fijos. Cada usuario accede únicamente a las funcionalidades que permiten los permisos de su rol.

### Notificaciones

El sistema envía correos electrónicos para:

- **Crear la contraseña:** al registrar un usuario, este recibe un enlace para definir su propia contraseña.
- **Recuperar la contraseña:** el usuario recibe un código de un solo uso.
- **Avisar el vencimiento:** el cliente recibe un aviso cuando su membresía entra en el período de días de aviso configurado. El Administrador y el Recepcionista consultan las membresías próximas a vencer desde el sistema.

---

## Roles del sistema

### Administrador

Administra y supervisa la información general del gimnasio y parametriza el sistema. Tiene todas las capacidades del Recepcionista y, además, las funciones exclusivas de administración:

- Editar y desactivar clientes.
- Parametrizar tipos de membresía, sus actividades incluidas y sus beneficios.
- Gestionar actividades, espacios y la programación de actividades.
- Editar entrenadores y cambiar su estado.
- Consultar el panel de control y configurar los días de aviso de vencimiento.
- Registrar usuarios de los cuatro roles.
- Administrar roles y configurar los permisos de cada rol.

### Recepcionista

Realiza las actividades operativas y de atención del gimnasio:

- Registrar, consultar y editar clientes.
- Consultar el catálogo de membresías, asignar y renovar membresías.
- Consultar las actividades programadas, sus inscritos y entrenadores.
- Registrar y consultar entrenadores y definir su horario fijo.

### Entrenador

Dirige las actividades programadas que se le asignan:

- Consultar las actividades que tiene asignadas y sus horarios.
- Consultar la información de esas actividades.

### Cliente

Utiliza los servicios del gimnasio mediante una cuenta personal:

- Consultar su información personal.
- Consultar su membresía, las actividades y beneficios que incluye, sus límites, su estado y su vencimiento.
- Consultar las actividades programadas disponibles.
- Inscribirse en las actividades incluidas en su membresía y cancelar sus inscripciones.
- Consultar las actividades en las que está inscrito.

---

## Estructura del repositorio

```
├── backend/             Microservicios Spring Boot (uno por carpeta)
├── frontend/
│   ├── web/
│   └── movil/
├── database/            Script de la base de datos (schema.sql)
└── docs/
    ├── 01-epicas-historias/
    ├── 02-requerimientos/
    ├── 03-uml/
    ├── 04-base-de-datos/
    ├── 05-mockups/
    ├── 06-arquitectura/
    └── assets/          Diagramas, imágenes y capturas
```

---

## Documentación

| Documento | Contenido |
| --- | --- |
| [Épicas e historias de usuario](docs/01-epicas-historias/) | Usuarios del sistema, épicas e historias de usuario con sus criterios. |
| [Requerimientos](docs/02-requerimientos/) | Requerimientos funcionales y no funcionales, reglas de negocio y restricciones. |
| [UML](docs/03-uml/) | Diagramas de casos de uso, clases, secuencia y actividades. |
| [Base de datos](docs/04-base-de-datos/) | Modelo conceptual, lógico y físico. |
| [Mockups](docs/05-mockups/) | Navegación, diseño de pantallas web y móvil, componentes y flujos. |
| [Arquitectura](docs/06-arquitectura/) | Arquitectura de microservicios. |