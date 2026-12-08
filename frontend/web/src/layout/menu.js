// Opciones del menú y roles que pueden verlas
// App.jsx usa esta misma lista para proteger cada ruta, así el menú y los permisos no se desfasan.
// Para agregar una pantalla al menú: se agrega aquí y se crea su ruta en App.jsx.
// icono: nombre del dibujo en componentes/Icono.jsx.
export const OPCIONES_MENU = [
  // Administrador y Recepcionista (menú lateral)
  { texto: 'Inicio', ruta: '/inicio', icono: 'inicio', roles: ['Administrador', 'Recepcionista'] },
  { texto: 'Clientes', ruta: '/clientes', icono: 'clientes', roles: ['Administrador', 'Recepcionista'] },
  { texto: 'Membresías', ruta: '/membresias', icono: 'membresias', roles: ['Administrador', 'Recepcionista'] },
  { texto: 'Beneficios', ruta: '/beneficios', icono: 'beneficios', roles: ['Administrador'] },
  { texto: 'Actividades', ruta: '/actividades', icono: 'actividades', roles: ['Administrador'] },
  { texto: 'Espacios', ruta: '/espacios', icono: 'espacios', roles: ['Administrador'] },
  { texto: 'Programación', ruta: '/programacion', icono: 'programacion', roles: ['Administrador', 'Recepcionista'] },
  { texto: 'Entrenadores', ruta: '/entrenadores', icono: 'persona', roles: ['Administrador', 'Recepcionista'] },
  { texto: 'Usuarios', ruta: '/usuarios', icono: 'persona', roles: ['Administrador'] },
  { texto: 'Roles y permisos', ruta: '/roles', icono: 'roles', roles: ['Administrador'] },
  { texto: 'Configuración', ruta: '/configuracion', icono: 'configuracion', roles: ['Administrador'] },

  // Cliente (barra inferior en celular)
  { texto: 'Mi membresía', ruta: '/cliente/membresia', icono: 'membresias', roles: ['Cliente'] },
  { texto: 'Actividades', ruta: '/cliente/actividades', icono: 'actividades', roles: ['Cliente'] },
  { texto: 'Inscripciones', ruta: '/cliente/inscripciones', icono: 'inscripciones', roles: ['Cliente'] },

  // Entrenador (barra inferior en celular)
  { texto: 'Mis actividades', ruta: '/entrenador/actividades', icono: 'actividades', roles: ['Entrenador'] },
  { texto: 'Mi horario', ruta: '/entrenador/horario', icono: 'horario', roles: ['Entrenador'] },
]

// Devuelve solo las opciones que puede ver un rol
export function opcionesDelRol(rol) {
  return OPCIONES_MENU.filter((opcion) => opcion.roles.includes(rol))
}

// Cliente y Entrenador usan barra inferior en el celular; los demás, menú lateral desplegable
export function usaBarraInferior(rol) {
  return rol === 'Cliente' || rol === 'Entrenador'
}