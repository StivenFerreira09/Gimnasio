// Pantalla a la que llega cada rol después de iniciar sesión
// (según la estructura de navegación de los mockups)
const RUTA_INICIAL_POR_ROL = {
  Administrador: '/inicio',
  Recepcionista: '/inicio',
  Cliente: '/cliente/membresia',
  Entrenador: '/entrenador/actividades',
}

export function rutaInicial(rol) {
  return RUTA_INICIAL_POR_ROL[rol] || '/login'
}