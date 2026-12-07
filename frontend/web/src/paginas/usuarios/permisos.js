// Cada permiso tiene su nombre en el backend (tabla permiso de database/schema.sql)
// y el texto corto que ve el administrador.
// Si el backend agrega un permiso que no está aquí, la pantalla lo muestra en el grupo "Otros"
// con la descripción que envía ms-autenticacion.
export const GRUPOS_PERMISOS = [
    {
        titulo: 'Clientes',
        permisos: [
            { nombre: 'CLIENTE_REGISTRAR', texto: 'Registrar clientes' },
            { nombre: 'CLIENTE_CONSULTAR', texto: 'Consultar clientes' },
            { nombre: 'CLIENTE_BUSCAR', texto: 'Buscar clientes' },
            { nombre: 'CLIENTE_EDITAR', texto: 'Editar clientes' },
            { nombre: 'CLIENTE_CAMBIAR_ESTADO', texto: 'Activar o desactivar clientes' },
            { nombre: 'MEMBRESIA_CONSULTAR_CLIENTE', texto: 'Consultar membresía de un cliente' },
        ],
    },
    {
        titulo: 'Membresías',
        permisos: [
            { nombre: 'TIPO_MEMBRESIA_CREAR', texto: 'Crear tipos de membresía' },
            { nombre: 'TIPO_MEMBRESIA_CONSULTAR', texto: 'Consultar catálogo de membresías' },
            { nombre: 'MEMBRESIA_ASIGNAR', texto: 'Asignar membresías' },
            { nombre: 'MEMBRESIA_CONSULTAR_ESTADO', texto: 'Consultar membresías por estado' },
            { nombre: 'MEMBRESIA_RENOVAR', texto: 'Renovar membresías' },
            { nombre: 'BENEFICIO_GESTIONAR', texto: 'Gestionar beneficios' },
            { nombre: 'TIPO_MEMBRESIA_CONFIGURAR', texto: 'Configurar actividades y beneficios del plan' },
        ],
    },
    {
        titulo: 'Actividades',
        permisos: [
            { nombre: 'PROGRAMACION_CREAR', texto: 'Programar actividades' },
            { nombre: 'PROGRAMACION_ASIGNAR_ENTRENADOR', texto: 'Asignar o cambiar entrenador' },
            { nombre: 'PROGRAMACION_CONSULTAR', texto: 'Consultar actividades programadas' },
            { nombre: 'INSCRIPCION_CONSULTAR_PROGRAMACION', texto: 'Consultar inscritos de una programación' },
            { nombre: 'ACTIVIDAD_GESTIONAR', texto: 'Gestionar actividades' },
            { nombre: 'ESPACIO_GESTIONAR', texto: 'Gestionar espacios' },
            { nombre: 'PROGRAMACION_CANCELAR', texto: 'Cancelar programaciones' },
            { nombre: 'INSCRIPCION_CREAR', texto: 'Inscribirse en actividades (cliente)' },
            { nombre: 'INSCRIPCION_CANCELAR', texto: 'Cancelar la propia inscripción (cliente)' },
            { nombre: 'INSCRIPCION_CONSULTAR_PROPIAS', texto: 'Consultar las propias inscripciones (cliente)' },
            { nombre: 'AGENDA_ENTRENADOR_CONSULTAR', texto: 'Consultar su agenda y horario (entrenador)' },
        ],
    },
    {
        titulo: 'Entrenadores y acceso',
        permisos: [
            { nombre: 'ENTRENADOR_REGISTRAR', texto: 'Registrar entrenadores' },
            { nombre: 'ENTRENADOR_EDITAR', texto: 'Editar entrenadores' },
            { nombre: 'ENTRENADOR_CONSULTAR', texto: 'Consultar entrenadores' },
            { nombre: 'ENTRENADOR_CONSULTAR_ASIGNADO', texto: 'Consultar entrenador asignado' },
            { nombre: 'HORARIO_ENTRENADOR_DEFINIR', texto: 'Definir horario fijo' },
            { nombre: 'ENTRENADOR_CAMBIAR_ESTADO', texto: 'Activar o desactivar entrenadores' },
            { nombre: 'USUARIO_ADMINISTRATIVO_REGISTRAR', texto: 'Registrar administradores y recepcionistas' },
            { nombre: 'DASHBOARD_CONSULTAR', texto: 'Consultar el dashboard' },
            { nombre: 'CONFIGURACION_AVISO_VENCIMIENTO', texto: 'Configurar días de aviso de vencimiento' },
            { nombre: 'ROL_PERMISO_ADMINISTRAR', texto: 'Administrar roles y permisos' },
        ],
    },
]

// Permisos que solo puede tener el Administrador: no se le pueden quitar ni dar a otro rol.
// Es la misma regla que valida RolService en ms-autenticacion (error PERMISO_EXCLUSIVO).
export const PERMISOS_EXCLUSIVOS = ['ROL_PERMISO_ADMINISTRAR', 'USUARIO_ADMINISTRATIVO_REGISTRAR']