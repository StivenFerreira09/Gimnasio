import axios from 'axios'

// Clave con la que se guarda la sesión en el navegador (la usa también AuthContext)
export const CLAVE_SESION = 'gimnasio_sesion'

// Cliente HTTP para hablar con el backend.
// Todas las pantallas usan este cliente: así la URL del gateway y el token se configuran en un solo lugar.
// La URL viene del archivo .env del frontend (VITE_API_URL); si no existe, usa la del gateway local.
const cliente = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080/api',
})

// Antes de cada petición: si hay sesión, agrega el token en el encabezado Authorization
cliente.interceptors.request.use((configuracion) => {
  const sesion = JSON.parse(localStorage.getItem(CLAVE_SESION))
  if (sesion && sesion.token) {
    configuracion.headers.Authorization = `Bearer ${sesion.token}`
  }
  return configuracion
})

// Después de cada respuesta: si el gateway responde 401 (sin token, token inválido o vencido),
// se borra la sesión y se envía al usuario al login.
// El login es la excepción: allí un 401 significa "correo o contraseña incorrectos".
cliente.interceptors.response.use(
  (respuesta) => respuesta,
  (error) => {
    const esLogin = error.config && error.config.url === '/autenticacion/login'
    if (error.response && error.response.status === 401 && !esLogin) {
      localStorage.removeItem(CLAVE_SESION)
      window.location.href = '/login'
    }
    return Promise.reject(error)
  },
)

// Saca el mensaje de error que envía el backend dentro de ApiResponse (error.message).
// Si no hay respuesta (por ejemplo, el gateway está apagado), devuelve un mensaje general.
export function obtenerMensajeError(error) {
  if (error.response && error.response.data && error.response.data.error) {
    return error.response.data.error.message
  }
  return 'No se pudo conectar con el servidor. Intente de nuevo más tarde.'
}

// Saca el código de error que envía el backend (error.code), por ejemplo "CODIGO_INCORRECTO".
// Sirve para decidir qué hacer en la pantalla según el tipo de error.
export function obtenerCodigoError(error) {
  if (error.response && error.response.data && error.response.data.error) {
    return error.response.data.error.code
  }
  return null
}

// Saca los errores por campo que envía el backend (error.details), por ejemplo
// { contrasena: "La contraseña debe tener entre 8 y 20 caracteres" }
export function obtenerDetallesError(error) {
  if (error.response && error.response.data && error.response.data.error) {
    return error.response.data.error.details || {}
  }
  return {}
}

export default cliente