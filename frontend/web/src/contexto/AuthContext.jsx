import { createContext, useContext, useState } from 'react'
import cliente, { CLAVE_SESION } from '../api/cliente.js'

// Contexto de autenticación: guarda la sesión del usuario y la comparte con toda la aplicación.
// Cualquier pantalla puede saber quién inició sesión, su rol y sus permisos con useAuth().
const AuthContext = createContext(null)

// Lee la sesión guardada en el navegador. Si ya venció, la borra y devuelve null
function leerSesionGuardada() {
  const sesion = JSON.parse(localStorage.getItem(CLAVE_SESION))
  if (sesion && sesion.expiraEn > Date.now()) {
    return sesion
  }
  localStorage.removeItem(CLAVE_SESION)
  return null
}

export function AuthProvider({ children }) {
  // Al abrir la aplicación se recupera la sesión, para no pedir login en cada recarga
  const [sesion, setSesion] = useState(leerSesionGuardada)

  // Inicia sesión en ms-autenticacion (a través del gateway) y guarda los datos que devuelve.
  // Si las credenciales son incorrectas, axios lanza un error que la pantalla de login muestra.
  async function iniciarSesion(correo, contrasena) {
    const respuesta = await cliente.post('/autenticacion/login', { correo, contrasena })
    const datos = respuesta.data.data // ApiResponse: los datos van dentro de "data"

    const nuevaSesion = {
      token: datos.token,
      expiraEn: Date.now() + datos.expiraEnSegundos * 1000, // fecha en que vence el token
      idUsuario: datos.idUsuario,
      nombre: datos.nombre,
      rol: datos.rol, // Administrador, Recepcionista, Entrenador o Cliente
      permisos: datos.permisos,
    }
    localStorage.setItem(CLAVE_SESION, JSON.stringify(nuevaSesion))
    setSesion(nuevaSesion)
    return nuevaSesion
  }

  // Cierra la sesión: con JWT basta con borrar el token del navegador
  function cerrarSesion() {
    localStorage.removeItem(CLAVE_SESION)
    setSesion(null)
  }

  // Indica si el usuario tiene un permiso, por ejemplo tienePermiso('CLIENTE_REGISTRAR').
  // Sirve para ocultar botones; la validación real la hace siempre el backend
  function tienePermiso(permiso) {
    return sesion !== null && sesion.permisos.includes(permiso)
  }

  const valor = { sesion, iniciarSesion, cerrarSesion, tienePermiso }

  return <AuthContext.Provider value={valor}>{children}</AuthContext.Provider>
}

// Forma de usar el contexto en cualquier componente: const { sesion } = useAuth()
// eslint-disable-next-line react-refresh/only-export-components
export function useAuth() {
  return useContext(AuthContext)
}