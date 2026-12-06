// Opciones del menú y roles que pueden verlas
// App.jsx usa esta misma lista para proteger cada ruta, así el menú y los permisos no se desfasan.
// Para agregar una pantalla al menú: se agrega aquí y se crea su ruta en App.jsx.
export const OPCIONES_MENU = [
  // Administrador y Recepcionista (menú lateral)
  { texto: 'Inicio', ruta: '/inicio', roles: ['Administrador', 'Recepcionista'] },
  { texto: 'Clientes', ruta: '/clientes', roles: ['Administrador', 'Recepcionista'] },
  { texto: 'Membresías', ruta: '/membresias', roles: ['Administrador', 'Recepcionista'] },
  { texto: 'Beneficios', ruta: '/beneficios', roles: ['Administrador'] },
  { texto: 'Actividades', ruta: '/actividades', roles: ['Administrador'] },
  { texto: 'Espacios', ruta: '/espacios', roles: ['Administrador'] },
  { texto: 'Programación', ruta: '/programacion', roles: ['Administrador', 'Recepcionista'] },
  { texto: 'Entrenadores', ruta: '/entrenadores', roles: ['Administrador', 'Recepcionista'] },
  { texto: 'Usuarios', ruta: '/usuarios', roles: ['Administrador'] },
  { texto: 'Roles y permisos', ruta: '/roles', roles: ['Administrador'] },
  { texto: 'Configuración', ruta: '/configuracion', roles: ['Administrador'] },

  // Cliente (barra inferior en celular)
  { texto: 'Mi membresía', ruta: '/cliente/membresia', roles: ['Cliente'] },
  { texto: 'Actividades', ruta: '/cliente/actividades', roles: ['Cliente'] },
  { texto: 'Inscripciones', ruta: '/cliente/inscripciones', roles: ['Cliente'] },

  // Entrenador (barra inferior en celular)
  { texto: 'Mis actividades', ruta: '/entrenador/actividades', roles: ['Entrenador'] },
  { texto: 'Mi horario', ruta: '/entrenador/horario', roles: ['Entrenador'] },
]

// Devuelve solo las opciones que puede ver un rol
export function opcionesDelRol(rol) {
  return OPCIONES_MENU.filter((opcion) => opcion.roles.includes(rol))
}

// Cliente y Entrenador usan barra inferior en el celular; los demás, menú lateral desplegable
export function usaBarraInferior(rol) {
  return rol === 'Cliente' || rol === 'Entrenador'
}